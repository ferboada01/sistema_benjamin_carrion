ALTER TABLE students
    ALTER COLUMN identification_country TYPE VARCHAR(2)
    USING btrim(identification_country);

ALTER TABLE students
    ADD CONSTRAINT ck_students_identification_country_length
    CHECK (char_length(identification_country) = 2);

ALTER TABLE representatives
    ALTER COLUMN identification_country TYPE VARCHAR(2)
    USING btrim(identification_country);

ALTER TABLE representatives
    ADD CONSTRAINT ck_representatives_identification_country_length
    CHECK (identification_country IS NULL OR char_length(identification_country) = 2);
