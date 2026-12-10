// Typed models mirroring the InterviewForge Spring Boot API (/api/v1).
// Source: README.md, docs/api.md and the backend *Dtos.java records.

export type UUID = string;
export type ISODate = string;
export type UserRole = "STUDENT" | "ADMIN";
export type Difficulty = "EASY" | "MEDIUM" | "HARD";
export type QuestionType = "MCQ" | "TEXT";
export type SessionStatus = "IN_PROGRESS" | "COMPLETED" | string;
export type TopicLevel = "NOT_ENOUGH_DATA" | "NEEDS_WORK" | "DEVELOPING" | "STRONG";

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// Accounts
export interface User {
  id: UUID;
  email: string;
  role: UserRole;
  displayName: string;
  createdAt: ISODate;
}
export interface AuthResponse {
  accessToken: string;
  tokenType: "Bearer" | string;
  expiresAt: ISODate;
  user: User;
}
export interface RegisterRequest {
  email: string;
  password: string;
  displayName: string;
}
export interface LoginRequest {
  email: string;
  password: string;
}

// Question bank (student-safe — never contains answer keys)
export interface Topic {
  id: UUID;
  name: string;
  slug: string;
  description: string | null;
  active: boolean;
}
export interface Tag {
  id: UUID;
  name: string;
  slug: string;
  active: boolean;
}
export interface QuestionSummary {
  id: UUID;
  title: string;
  questionText: string;
  difficulty: Difficulty;
  type: QuestionType;
  options: string[] | null;
  topic: Topic;
  tags: Tag[];
  createdAt: ISODate;
  scenarioContext: string | null;
  interviewStage: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
  sourceVerifiedAt: ISODate | null;
}
export interface QuestionFilters {
  topicId?: UUID | undefined;
  tagId?: UUID | undefined;
  difficulty?: Difficulty | undefined;
  search?: string | undefined;
  page?: number;
  size?: number;
}

// Practice
export interface CreatePracticeRequest {
  topicId?: UUID | undefined;
  difficulty?: Difficulty | undefined;
  type?: QuestionType | undefined;
  questionCount: number;
}
export interface PracticePrompt {
  questionId: UUID;
  position: number;
  title: string;
  questionText: string;
  difficulty: Difficulty;
  type: QuestionType;
  options: string[] | null;
  scenarioContext: string | null;
  interviewStage: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
  sourceVerifiedAt: ISODate | null;
}
export interface PracticeSessionSummary {
  sessionId: UUID;
  status: SessionStatus;
  startedAt: ISODate;
  completedAt: ISODate | null;
  type: QuestionType;
  questionCount: number;
  answeredCount: number;
  correctCount: number;
  scorePercent: number | null;
}
export interface CreatePracticeResponse {
  session: PracticeSessionSummary;
  questions: PracticePrompt[];
}
export type SubmitPracticeAnswer =
  | { questionId: UUID; selectedOptionIndex: number; confidenceRating?: number }
  | { questionId: UUID; answerText: string; confidenceRating?: number };
export interface PracticeAnswerResponse {
  sessionId: UUID;
  questionId: UUID;
  status: SessionStatus;
  correct: boolean | null;
  correctOptionIndex: number | null;
  answerText: string | null;
  explanation: string | null;
  answeredAt: ISODate;
  answeredCount: number;
  questionCount: number;
  scorePercent: number | null;
  optionExplanations: string[];
  theoryNotes: string | null;
  workplaceExample: string | null;
  misconceptionLabel: string | null;
  confidenceRating: number | null;
}
export interface PracticeQuestionReview {
  questionId: UUID;
  position: number;
  title: string;
  questionText: string;
  difficulty: Difficulty;
  type: QuestionType;
  options: string[] | null;
  selectedOptionIndex: number | null;
  submittedAnswerText: string | null;
  correct: boolean | null;
  correctOptionIndex: number | null;
  answerText: string | null;
  explanation: string | null;
  answeredAt: ISODate | null;
  optionExplanations: string[];
  theoryNotes: string | null;
  workplaceExample: string | null;
  misconceptionLabel: string | null;
  scenarioContext: string | null;
  interviewStage: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
  sourceVerifiedAt: ISODate | null;
  confidenceRating: number | null;
}
export interface PracticeSessionDetail {
  session: PracticeSessionSummary;
  questions: PracticeQuestionReview[];
}

// Progress
export interface ProgressOverview {
  completedSessions: number;
  inProgressSessions: number;
  mcqQuestionsAnswered: number;
  mcqCorrectAnswers: number;
  accuracyPercent: number | null;
  recentAttempts: PracticeSessionSummary[];
}
export interface TopicPerformance {
  topicId: UUID;
  topicName: string;
  questionsAnswered: number;
  correctAnswers: number;
  accuracyPercent: number | null;
  level: TopicLevel;
  lastAttemptAt: ISODate | null;
}
export interface TopicProgress {
  minimumAttemptsForRating: number;
  topics: TopicPerformance[];
}
export interface LearningInsights {
  confidenceCalibration: { confidenceRating: number; answered: number; correct: number; accuracyPercent: number }[];
  recurringMisconceptions: { label: string; incorrectAnswers: number; mostRecentAt: ISODate }[];
  minimumAttemptsForInsight: number;
}

// Company preparation
export interface Company {
  id: UUID;
  name: string;
  slug: string;
  description: string | null;
  active: boolean;
}
export interface Role {
  id: UUID;
  companyId: UUID;
  companyName: string;
  name: string;
  slug: string;
  description: string | null;
  active: boolean;
}
export interface TopicLink {
  topicId: UUID;
  topicName: string;
  relevance: number;
}
export interface SkillLink {
  skillId: UUID;
  skillName: string;
  importance: number;
  topics: TopicLink[];
}
export interface RoleDetail {
  role: Role;
  skills: SkillLink[];
}
export interface PreparationSetSummary {
  id: UUID;
  roleId: UUID;
  roleName: string;
  companyName: string;
  title: string;
  description: string | null;
  published: boolean;
  questionCount: number;
}
export interface PreparationSetDetail {
  set: PreparationSetSummary;
  questions: QuestionSummary[];
}

// Readiness
export interface TopicReadiness {
  topicId: UUID;
  topicName: string;
  relevance: number;
  combinedWeight: number;
  questionsAnswered: number;
  correctAnswers: number;
  accuracyPercent: number | null;
  reliableSample: boolean;
}
export interface SkillReadiness {
  skillId: UUID;
  skillName: string;
  importance: number;
  readinessScore: number | null;
  topics: TopicReadiness[];
}
export interface ReadinessAssessment {
  roleId: UUID;
  roleName: string;
  readinessScore: number | null;
  dataCoveragePercent: number;
  minimumAttemptsForReliableAccuracy: number;
  skills: SkillReadiness[];
  scoringMethod: string;
}
export interface StudyTask {
  topicId: UUID;
  topicName: string;
  skillName: string;
  importance: number;
  relevance: number;
  combinedWeight: number;
  questionsAnswered: number;
  currentAccuracyPercent: number | null;
  recommendedDifficulty: "EASY" | "MEDIUM" | "HARD" | null;
  recommendedQuestions: number;
  estimatedMinutes: number;
  priority: number;
  reasons: string[];
  adaptationReason: string;
}
export interface StudyPlan {
  roleId: UUID;
  roleName: string;
  targetAccuracyPercent: number;
  minimumAttemptsForReliableAccuracy: number;
  tasks: StudyTask[];
}

// Mock interviews
export interface MockSessionSummary {
  sessionId: UUID;
  roleId: UUID;
  roleName: string;
  status: SessionStatus;
  questionCount: number;
  answeredCount: number;
  startedAt: ISODate;
  completedAt: ISODate | null;
  mode: "TEXT" | "VOICE";
  audioStored: false;
}
export interface MockPrompt {
  questionId: UUID;
  position: number;
  skillName: string;
  title: string;
  questionText: string;
  difficulty: Difficulty;
}
export interface CreateMockResponse {
  session: MockSessionSummary;
  questions: MockPrompt[];
}
export interface SubmitMockAnswer {
  questionId: UUID;
  answerText: string;
  selfRating: number;
  transcriptConsent?: boolean;
}
export interface SubmitMockFollowUp {
  answerText: string;
  transcriptConsent?: boolean;
}
export interface MockAnswerResponse {
  session: MockSessionSummary;
  questionId: UUID;
  selfRating: number;
}
export interface MockAnswerDetail extends MockPrompt {
  answerText: string | null;
  selfRating: number | null;
  answeredAt: ISODate | null;
  evaluationCriteria: string | null;
  followUpPrompt: string | null;
  feedback: MockAnswerFeedback | null;
  transcriptConsentAt: ISODate | null;
  followUpAnswerText: string | null;
  followUpAnsweredAt: ISODate | null;
  followUpTranscriptConsentAt: ISODate | null;
}
export interface MockAnswerFeedback {
  wordCount: number;
  strengths: string[];
  improvements: string[];
  rubricEvidence: {
    criterion: string;
    possibleOverlapTerms: string[];
    coachingNote: string;
  }[];
  methodDisclosure: string;
}
export interface MockSkillResult {
  skillId: UUID;
  skillName: string;
  importance: number;
  questionsAnswered: number;
  questionCount: number;
  completionPercent: number;
  selfRatingAverage: number | null;
}
export interface MockSessionDetail {
  session: MockSessionSummary;
  questions: MockAnswerDetail[];
  skillResults: MockSkillResult[];
  assessmentMethod: string;
  privacyNotice: string;
}
export interface MockInterviewPrivacyPolicy {
  audioUploadAccepted: false;
  audioStored: false;
  transcriptConsentRequiredForVoice: boolean;
  transcriptDeletionAvailable: boolean;
  typedFallbackAvailable: boolean;
  notice: string;
}

export interface ReviewQueueItem {
  questionId: UUID;
  title: string;
  questionText: string;
  difficulty: Difficulty;
  options: string[];
  dueAt: ISODate;
  intervalDays: number;
  lastConfidence: number | null;
  misconceptionLabel: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
}
export interface PreparationGoal {
  targetRoleId: UUID | null;
  interviewDate: string | null;
  weeklyStudyMinutes: number | null;
  jobDescription: string | null;
  jobPostingUrl: string | null;
  jobPostingRetrievedOn: string | null;
}

export interface JobRequirementEvidenceMap {
  roleId: UUID;
  roleName: string;
  companyName: string;
  jobPostingUrl: string | null;
  jobPostingRetrievedOn: string | null;
  requirementCount: number;
  mappedRequirementCount: number;
  unmappedRequirementCount: number;
  requirements: {
    requirementText: string;
    matchStatus: "MAPPED" | "NOT_MAPPED";
    skills: {
      skillId: UUID;
      skillName: string;
      roleImportance: number;
      practiceStatus: "HAS_PRACTICE_HISTORY" | "NO_PRACTICE_HISTORY";
      topics: {
        topicId: UUID;
        topicName: string;
        relevance: number;
        publishedQuestionCount: number;
        questionsAnswered: number;
        accuracyPercent: number | null;
        reliableSample: boolean;
      }[];
    }[];
  }[];
  matchingMethod: string;
  guidance: string;
}

export type ExperienceType = "WORK" | "PROJECT" | "EDUCATION" | "VOLUNTEER" | "OTHER";
export interface ExperienceCompetency {
  id: UUID;
  name: string;
  description: string | null;
}
export interface ExperienceStoryInput {
  title: string;
  experienceType: ExperienceType;
  context: string | null;
  situation: string;
  task: string;
  actions: string;
  result: string;
  learning: string | null;
  skillIds: UUID[];
}
export interface ExperienceStory extends ExperienceStoryInput {
  id: UUID;
  competencies: ExperienceCompetency[];
  createdAt: ISODate;
  updatedAt: ISODate;
}

// Branching workplace case practice
export type CaseNodeType = "START" | "DECISION" | "OUTCOME";
export type DecisionQuality = "STRONG" | "VIABLE" | "RISKY";
export type WorkplaceCaseStatus = "IN_PROGRESS" | "COMPLETED";
export interface WorkplaceCaseSummary {
  id: UUID;
  title: string;
  slug: string;
  description: string | null;
  roleId: UUID;
  roleName: string;
  topicId: UUID;
  topicName: string;
  difficulty: Difficulty;
  estimatedMinutes: number;
  learningObjective: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
  sourceVerifiedAt: ISODate | null;
}
export interface WorkplaceCaseChoiceInput {
  choiceKey: string;
  choiceLabel: string;
  choiceText: string;
  decisionQuality: DecisionQuality;
  explanation: string;
  whenAppropriate?: string | null;
  tradeoffSummary?: string | null;
  misconceptionLabel?: string | null;
  nextNodeKey: string;
}
export interface WorkplaceCaseNodeInput {
  nodeKey: string;
  nodeType: CaseNodeType;
  heading: string;
  situationText: string;
  lessonText?: string | null;
  choices?: WorkplaceCaseChoiceInput[];
}
export interface AdminWorkplaceCaseInput {
  title: string;
  slug?: string | null;
  description?: string | null;
  roleId: UUID;
  topicId: UUID;
  difficulty: Difficulty;
  estimatedMinutes: number;
  scenarioIntro: string;
  learningObjective?: string | null;
  sourceType?: string | null;
  sourceLabel?: string | null;
  sourceUrl?: string | null;
  sourceVerifiedAt?: ISODate | null;
  published: boolean;
  nodes: WorkplaceCaseNodeInput[];
}
export interface AdminWorkplaceCaseDetail {
  workplaceCase: WorkplaceCaseSummary;
  scenarioIntro: string;
  published: boolean;
  archived: boolean;
  nodes: WorkplaceCaseNodeInput[];
  createdAt: ISODate;
  updatedAt: ISODate;
}
export interface CaseChoicePrompt {
  choiceKey: string;
  choiceLabel: string;
  choiceText: string;
}
export interface CaseNodePrompt {
  nodeKey: string;
  nodeType: CaseNodeType;
  heading: string;
  situationText: string;
  lessonText: string | null;
  choices: CaseChoicePrompt[];
}
export interface WorkplaceCaseSessionSummary {
  sessionId: UUID;
  caseId: UUID;
  caseTitle: string;
  roleId: UUID;
  roleName: string;
  difficulty: Difficulty;
  status: WorkplaceCaseStatus;
  decisionCount: number;
  totalPoints: number;
  decisionScorePercent: number | null;
  startedAt: ISODate;
  completedAt: ISODate | null;
}
export interface StartWorkplaceCaseResponse {
  session: WorkplaceCaseSessionSummary;
  scenarioIntro: string;
  learningObjective: string | null;
  sourceType: string | null;
  sourceLabel: string | null;
  sourceUrl: string | null;
  sourceVerifiedAt: ISODate | null;
  currentNode: CaseNodePrompt;
}
export interface WorkplaceCaseDecisionReview {
  position: number;
  nodeHeading: string;
  choiceLabel: string;
  choiceText: string;
  decisionQuality: DecisionQuality;
  qualityPoints: number;
  explanation: string;
  whenAppropriate: string | null;
  tradeoffSummary: string | null;
  misconceptionLabel: string | null;
  nextNodeKey: string;
  answeredAt: ISODate;
  choiceFeedback: {
    choiceKey: string;
    choiceLabel: string;
    choiceText: string;
    decisionQuality: DecisionQuality;
    qualityPoints: number;
    explanation: string;
    whenAppropriate: string | null;
    tradeoffSummary: string | null;
    misconceptionLabel: string | null;
    selected: boolean;
  }[];
}
export interface WorkplaceCaseSessionDetail {
  session: WorkplaceCaseSessionSummary;
  scenarioIntro: string;
  learningObjective: string | null;
  currentNode: CaseNodePrompt;
  decisions: WorkplaceCaseDecisionReview[];
}
export interface WorkplaceCaseDecisionResponse {
  session: WorkplaceCaseSessionSummary;
  decision: WorkplaceCaseDecisionReview;
  nextNode: CaseNodePrompt;
}

// RFC 7807 problem+json error body
export interface ProblemDetail {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
}
