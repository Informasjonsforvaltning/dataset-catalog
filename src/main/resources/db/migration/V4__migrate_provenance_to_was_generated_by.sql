-- Provenance (dct:provenance) is replaced by wasGeneratedBy (prov:wasGeneratedBy) with values from
-- the provenance-activity-type vocabulary, and "nasjonal" by isAuthoritative (dqvno:isAuthoritative).
CREATE FUNCTION pg_temp.provenance_code(provenance text) RETURNS text AS $$
SELECT lower(substring(provenance FROM '^https?://data\.brreg\.no/datakatalog/prov(?:inens|enance)/([A-Za-z]+)$'))
$$ LANGUAGE sql IMMUTABLE;

UPDATE datasets
SET data = data || jsonb_build_object(
    'wasGeneratedBy',
    jsonb_build_array(
        CASE pg_temp.provenance_code(data ->> 'provenance')
            WHEN 'bruker' THEN 'https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-user'
            WHEN 'tredjepart' THEN 'https://data.norge.no/vocabulary/provenance-activity-type#collecting-from-third-party'
            WHEN 'vedtak' THEN 'https://data.norge.no/vocabulary/provenance-activity-type#administrative-decision'
        END
    )
)
WHERE pg_temp.provenance_code(data ->> 'provenance') IN ('bruker', 'tredjepart', 'vedtak')
    AND NOT data ? 'wasGeneratedBy';

UPDATE datasets
SET data = data || jsonb_build_object('isAuthoritative', true)
WHERE pg_temp.provenance_code(data ->> 'provenance') = 'nasjonal'
    AND NOT data ? 'isAuthoritative';
