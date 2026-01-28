alter table user_segments
drop constraint ck_user_segments_type;

alter table user_segments
    add constraint ck_user_segments_type
        check ((segment_type)::text = ANY
    ((ARRAY [
    'STATIC'::character varying,
    'DYNAMIC'::character varying,
    'MANUAL'::character varying,
    'POINTS'::character varying
    ])::text[]));

alter table user_segments
    add column IF NOT EXISTS used_for_points boolean not null default false;
