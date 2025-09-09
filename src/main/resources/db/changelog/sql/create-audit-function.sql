CREATE OR REPLACE FUNCTION log_post_changes()
        RETURNS TRIGGER AS $$
        DECLARE
changed_fields JSONB := '{}'::JSONB;
            old_values JSONB := '{}'::JSONB;
            new_values JSONB := '{}'::JSONB;
            current_user_id UUID;
            action_type VARCHAR(20);
            post_exists BOOLEAN;
            has_changes BOOLEAN := false;
BEGIN
            -- Определяем действие
            IF TG_OP = 'INSERT' THEN
                action_type := 'CREATE';
                new_values := to_jsonb(NEW);
                has_changes := true;
            ELSIF TG_OP = 'UPDATE' THEN
                action_type := 'UPDATE';

                -- Проверяем изменения в конкретных полях
                IF OLD.title IS DISTINCT FROM NEW.title THEN
                    changed_fields := jsonb_set(changed_fields, '{title}', 'true');
                    old_values := jsonb_set(old_values, '{title}', to_jsonb(OLD.title));
                    new_values := jsonb_set(new_values, '{title}', to_jsonb(NEW.title));
                    has_changes := true;
END IF;

                IF OLD.content IS DISTINCT FROM NEW.content THEN
                    changed_fields := jsonb_set(changed_fields, '{content}', 'true');
                    old_values := jsonb_set(old_values, '{content}', to_jsonb(OLD.content));
                    new_values := jsonb_set(new_values, '{content}', to_jsonb(NEW.content));
                    has_changes := true;
END IF;

                IF OLD.status IS DISTINCT FROM NEW.status THEN
                    changed_fields := jsonb_set(changed_fields, '{status}', 'true');
                    old_values := jsonb_set(old_values, '{status}', to_jsonb(OLD.status));
                    new_values := jsonb_set(new_values, '{status}', to_jsonb(NEW.status));
                    has_changes := true;
END IF;

            ELSIF TG_OP = 'DELETE' THEN
                action_type := 'DELETE';
                old_values := to_jsonb(OLD);
                has_changes := true;

                -- Проверяем существует ли пост перед вставкой аудита
SELECT EXISTS (SELECT 1 FROM posts WHERE id = OLD.id) INTO post_exists;
IF NOT post_exists THEN
                    RETURN OLD;
END IF;
END IF;

            -- Получаем ID текущего пользователя из сессии
BEGIN
                current_user_id := current_setting('app.current_user_id', true)::UUID;
EXCEPTION WHEN OTHERS THEN
                current_user_id := NULL;
END;

            -- Вставляем запись только если есть изменения
            IF has_changes THEN
                INSERT INTO post_audit_log (
                    post_id,
                    user_id,
                    action,
                    changed_fields,
                    old_values,
                    new_values
                ) VALUES (
                    COALESCE(NEW.id, OLD.id),
                    current_user_id,
                    action_type,
                    changed_fields,
                    old_values,
                    new_values
                );
END IF;

RETURN COALESCE(NEW, OLD);
END;
        $$ LANGUAGE plpgsql SECURITY DEFINER;