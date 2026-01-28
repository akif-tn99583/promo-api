
ALTER TABLE promo.promotion_campaigns
    ADD COLUMN IF NOT EXISTS excluded_pick_up_zones jsonb,
    ADD COLUMN IF NOT EXISTS excluded_drop_off_zones jsonb;

COMMENT ON COLUMN promo.promotion_campaigns.excluded_pick_up_zones IS 'Zones to exclude from pickup locations - takes precedence over target_pick_up_zones';
COMMENT ON COLUMN promo.promotion_campaigns.excluded_drop_off_zones IS 'Zones to exclude from dropoff locations - takes precedence over target_drop_off_zones';