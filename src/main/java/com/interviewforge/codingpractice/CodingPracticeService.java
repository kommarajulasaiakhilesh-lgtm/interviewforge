package com.interviewforge.codingpractice;

import static com.interviewforge.codingpractice.CodingPracticeDtos.*;

import com.interviewforge.questionbank.ResourceNotFoundException;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CodingPracticeService {
    private final CodingProblemRepository problems;
    private final CodingTestCaseRepository testCases;
    private final CodingSessionRepository sessions;
    private final Clock clock;

    @Autowired
    public CodingPracticeService(CodingProblemRepository problems, CodingTestCaseRepository testCases,
            CodingSessionRepository sessions) {
        this(problems, testCases, sessions, Clock.systemUTC());
    }

    CodingPracticeService(CodingProblemRepository problems, CodingTestCaseRepository testCases,
            CodingSessionRepository sessions, Clock clock) {
        this.problems = problems; this.testCases = testCases; this.sessions = sessions; this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummary> listProblems() {
        return problems.findAllByActiveTrueOrderByDifficultyAscTitleAsc().stream().map(this::summary).toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetail problem(String slug) {
        CodingProblem problem = findProblem(slug);
        List<SampleCase> samples = testCases.findAllByProblemIdAndSampleTrueOrderByPositionAsc(problem.getId()).stream()
                .map(testCase -> new SampleCase(testCase.getInputText(), testCase.getExpectedOutput())).toList();
        return new ProblemDetail(problem.getId(), problem.getSlug(), problem.getTitle(), problem.getDifficulty(),
                problem.getStatement(), problem.getInputFormat(), problem.getOutputFormat(), problem.getTimeLimitMinutes(),
                problem.getSupportedLanguages(), samples);
    }

    public SessionResponse start(UUID userId, CreateSessionRequest request) {
        CodingProblem problem = findProblem(request.problemSlug());
        Instant now = Instant.now(clock);
        CodingSession session = sessions.save(new CodingSession(userId, problem.getId(), problem.getTimeLimitMinutes(), now));
        return response(session, problem);
    }

    public SessionResponse session(UUID userId, UUID sessionId) {
        CodingSession session = sessions.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Coding practice session", sessionId));
        session.expireIfPastDeadline(Instant.now(clock));
        CodingProblem problem = problems.findById(session.getProblemId())
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem", session.getProblemId()));
        return response(session, problem);
    }

    private CodingProblem findProblem(String slug) {
        return problems.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Coding problem", slug));
    }

    private ProblemSummary summary(CodingProblem problem) {
        return new ProblemSummary(problem.getId(), problem.getSlug(), problem.getTitle(), problem.getDifficulty(),
                problem.getTimeLimitMinutes(), problem.getSupportedLanguages());
    }

    private SessionResponse response(CodingSession session, CodingProblem problem) {
        return new SessionResponse(session.getId(), problem.getSlug(), problem.getTitle(), session.getStatus(),
                session.getStartedAt(), session.getDeadlineAt());
    }
}
