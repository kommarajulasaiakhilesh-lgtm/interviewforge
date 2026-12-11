UPDATE coding_test_cases
SET expected_output = '1 2'
WHERE id = md5('interviewforge-case:two-sum:1')::uuid
  AND problem_id = md5('interviewforge-coding:two-sum')::uuid;
