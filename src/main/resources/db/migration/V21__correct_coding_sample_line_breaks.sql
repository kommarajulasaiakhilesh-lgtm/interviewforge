UPDATE coding_test_cases
SET input_text = '4 7 2 9' || chr(10) || '9'
WHERE id = md5('interviewforge-case:two-sum:1')::uuid;

UPDATE coding_test_cases
SET input_text = '3 2 4' || chr(10) || '6'
WHERE id = md5('interviewforge-case:two-sum:2')::uuid;

UPDATE coding_test_cases
SET input_text = '3' || chr(10) || '1 3' || chr(10) || '2 6' || chr(10) || '8 10' || chr(10) || '15 18'
WHERE id = md5('interviewforge-case:intervals:1')::uuid;

UPDATE coding_test_cases
SET input_text = '2' || chr(10) || '1 4' || chr(10) || '4 5'
WHERE id = md5('interviewforge-case:intervals:2')::uuid;

UPDATE coding_test_cases
SET input_text = '3' || chr(10) || '1 10' || chr(10) || '2 3' || chr(10) || '4 8'
WHERE id = md5('interviewforge-case:intervals:3')::uuid;
