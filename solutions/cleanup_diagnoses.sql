-- =============================================================================================================
-- Approach:
-- 1. Processes all diagnosis terms in one query to minimize execution time and complexity.
-- 2. Removes compound terms like "HIV AND AIDS" before individual terms like "HIV" to prevent partial matches.
-- 3. Standardizes case by converting to lowercase for consistent pattern matching.
-- 4. Cleans formatting by replacing separators with spaces and trimming excess whitespace.
-- 5. Handles variations of the same diagnosis.
-- =============================================================================================================


UPDATE insurance_cover
SET name = TRIM(
    REPLACE(
        REPLACE(
            REPLACE(
                REPLACE(
                    REPLACE(
                        REPLACE(
                            REPLACE(
                                REPLACE(
                                    REPLACE(
                                        REPLACE(
                                            REPLACE(LOWER(name), 'covid-19', ''),
                                            'covid', ''
                                        ),
                                        'cancer', ''
                                    ),
                                    'hiv/aids', ''
                                ),
                                'hiv and aids', ''
                            ),
                            'hiv & aids', ''
                        ),
                        'hiv-aids', ''
                    ),
                    'hiv', ''
                ),
                '/', ' '
            ),
            '&', ' '
        ),
        '  ', ' '
    )
);