
Approach

-- =====================================================================================================================
-- Approach:
-- 1. Find duplicates within each individual claim.
--    - Use PARTITION BY claim_id, diagnosis_name to group records by claim and diagnosis combination.
-- 2. Number the duplicates.
--    - Use ROW_NUMBER() window function to assign sequential numbers to duplicates.
--    - ORDER BY diagnosis_id ensures consistent ordering (lowest ID gets number 1).
-- 3. Keep the first duplicate and return the rest for deletion (row_number > 1).
--    - Filter WHERE row_number > 1 to preserve the first occurrence and return all others for deletion.
-- =====================================================================================================================


WITH DUPLICATE_DIAGNOSES AS (
    SELECT
        diagnosis_id,
        claim_id,
        diagnosis_name,
        ROW_NUMBER() OVER (
            PARTITION BY claim_id, diagnosis_name
            ORDER BY diagnosis_id
        ) AS row_number
    FROM claim_diagnoses
    WHERE claim_id IN (
        -- 500 claim IDs
        1001, 1002, 1003, 1004, 1005, 1006, 1007, 1008, ......, 1500
    )
)
SELECT diagnosis_id
FROM DUPLICATE_DIAGNOSES
WHERE row_number > 1;
