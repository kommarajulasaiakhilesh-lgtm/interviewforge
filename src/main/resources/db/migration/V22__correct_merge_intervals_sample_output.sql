UPDATE coding_test_cases
SET expected_output = '1 6' || chr(10) || '8 10' || chr(10) || '15 18'
WHERE id = md5('interviewforge-case:intervals:1')::uuid;
