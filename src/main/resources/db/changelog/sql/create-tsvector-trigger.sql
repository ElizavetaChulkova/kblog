CREATE
OR REPLACE FUNCTION update_post_search_vector()
        RETURNS TRIGGER AS $$
BEGIN
            NEW.search_vector
:= to_tsvector('english', COALESCE(NEW.title, '') || ' ' || COALESCE(NEW.content, ''));
RETURN NEW;
END;
        $$
LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS posts_search_vector_trigger ON posts;
CREATE TRIGGER posts_search_vector_trigger
    BEFORE INSERT OR
UPDATE OF title, content
ON posts
    FOR EACH ROW EXECUTE FUNCTION update_post_search_vector();