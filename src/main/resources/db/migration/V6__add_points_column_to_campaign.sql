ALTER TABLE promo.promotion_campaigns
    ADD COLUMN IF NOT EXISTS is_purchasable boolean,
    ADD COLUMN IF NOT EXISTS required_points integer;