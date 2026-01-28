CREATE OR REPLACE PROCEDURE move_to_user_segment_membership()
    LANGUAGE plpgsql
AS $$
BEGIN
    -- Insert into user_segment_memberships, skip duplicates
    INSERT INTO promo.user_segment_memberships
    (user_id, segment_pid, source, last_evaluated_at, joined_at, expires_at, evaluated_by)
    SELECT user_id, segment_pid, source, last_evaluated_at, joined_at, expires_at, evaluated_by
    FROM promo.temp_user_segment_memberships
    ON CONFLICT (user_id, segment_pid) DO NOTHING;

    -- Delete temp data
    DELETE FROM promo.temp_user_segment_memberships;
END;
$$;