-- The mock interview API selects published TEXT questions. Earlier catalog migrations
-- only seeded MCQs, which left every role with an empty interview prompt pool.
WITH prompt_seed(prompt_no, title_suffix, question_template, behavioral_question, difficulty, interview_stage) AS (
    VALUES
        (1, 'Core concepts', 'Explain a key concept in %s and when you would choose to use it. Include an example and one limitation.',
         'Tell me about a time you received difficult feedback. How did you respond, and what changed afterward?', 'EASY', 'TECHNICAL_SCREEN'),
        (2, 'Investigating a problem', 'A production issue appears related to %s. What information would you collect first, and how would you investigate and validate a fix?',
         'Describe a disagreement with a teammate about how to solve a problem. How did you work through it, and what was the outcome?', 'MEDIUM', 'TECHNICAL_SCREEN'),
        (3, 'Trade-offs', 'Compare two approaches to a problem in %s. What trade-offs would guide your choice, and when might your preferred approach be wrong?',
         'Tell me about a project where the goal or requirements were unclear. How did you create clarity and make progress?', 'MEDIUM', 'TECHNICAL_SCREEN'),
        (4, 'Production design', 'Design or improve a production solution involving %s. Explain your design, likely failure cases, and how you would measure success.',
         'Tell me about a mistake or setback you owned. What actions did you take, and what did you learn?', 'HARD', 'TECHNICAL_SCREEN'),
        (5, 'Applied scenario', 'Walk through a realistic scenario involving %s, from requirements to implementation and testing. State your assumptions and how you would adapt if they changed.',
         'Describe a time you worked across roles or teams to deliver an outcome. How did you keep the work coordinated?', 'MEDIUM', 'TECHNICAL_SCREEN')
),
prompts AS (
    SELECT t.id AS topic_id,
           t.slug,
           t.name AS topic_name,
           p.prompt_no,
           CASE WHEN t.slug = 'behavioral-interviews'
                THEN CASE p.prompt_no
                     WHEN 1 THEN 'Feedback and growth'
                     WHEN 2 THEN 'Resolving disagreement'
                     WHEN 3 THEN 'Working through ambiguity'
                     WHEN 4 THEN 'Learning from a setback'
                     ELSE 'Cross-team collaboration'
                     END
                ELSE t.name || ': ' || p.title_suffix
           END AS title,
           CASE WHEN t.slug = 'behavioral-interviews'
                THEN p.behavioral_question
                ELSE format(p.question_template, t.name)
           END AS question_text,
           p.difficulty,
           CASE WHEN t.slug = 'behavioral-interviews'
                THEN 'Use a concise situation and task, explain your own actions, describe the result, and reflect on what you learned.'
                ELSE 'Explain the concept accurately, make assumptions clear, compare relevant trade-offs, give a concrete example, and describe how you would validate the result.'
           END AS evaluation_criteria,
           CASE WHEN t.slug = 'behavioral-interviews'
                THEN 'What did you learn, and how have you applied that lesson since?'
                ELSE 'What assumption would you test first, and how would the answer change your approach?'
           END AS follow_up_prompt,
           CASE WHEN t.slug = 'behavioral-interviews' THEN 'BEHAVIORAL' ELSE 'TECHNICAL_SCREEN' END AS interview_stage
    FROM topics t
    CROSS JOIN prompt_seed p
    WHERE t.active = TRUE
)
INSERT INTO questions (
    id, topic_id, title, question_text, difficulty, type, options_json, correct_option_index,
    answer_text, explanation, evaluation_criteria, follow_up_prompt, interview_stage,
    source_type, source_label, published, archived, created_at, updated_at
)
SELECT md5('interviewforge-role-interview:' || p.slug || ':' || p.prompt_no)::uuid,
       p.topic_id, p.title, p.question_text, p.difficulty, 'TEXT', NULL, NULL,
       NULL, NULL, p.evaluation_criteria, p.follow_up_prompt, p.interview_stage,
       'ORIGINAL', 'InterviewForge original', TRUE, FALSE, now(), now()
FROM prompts p
ON CONFLICT (id) DO NOTHING;
