-- Триггер для INSERT, UPDATE, DELETE
DROP TRIGGER IF EXISTS posts_audit_trigger ON posts;
CREATE TRIGGER posts_audit_trigger
    AFTER INSERT OR UPDATE OR DELETE ON posts
    FOR EACH ROW
    EXECUTE FUNCTION log_post_changes();

-- Дополнительный триггер для обновления только определенных полей
DROP TRIGGER IF EXISTS posts_audit_update_trigger ON posts;
CREATE TRIGGER posts_audit_update_trigger
    AFTER UPDATE OF title, content, status ON posts
    FOR EACH ROW
    WHEN (OLD.title IS DISTINCT FROM NEW.title
      OR OLD.content IS DISTINCT FROM NEW.content
      OR OLD.status IS DISTINCT FROM NEW.status)
EXECUTE FUNCTION log_post_changes();