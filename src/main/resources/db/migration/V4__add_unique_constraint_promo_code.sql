ALTER TABLE promo.promo_codes
    ADD CONSTRAINT uk_promo_codes_code UNIQUE (code);