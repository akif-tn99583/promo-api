package com.technonext.promo_engine.util;

public class AppRoutes {

    private static final String API_BASE = "/api/v1";

    public static class PromoUsageController {
        public static final String ROOT_URL = API_BASE + "/promo-usage";

        // Main Promo Availability & Application
        public static final String GET_AVAILABLE_PROMOS = "/get-available-promos";
        public static final String VALIDATE_PROMO_CODE = "/validate-promo-code";
        public static final String APPLY_PROMO = "/apply-promo";
        public static final String CALCULATE_DISCOUNT = "/calculate-discount";

        // User Promo Information
        public static final String GET_MY_PROMOS = "/get-my-promos";
        public static final String REDEEM_PROMO = "/redeem-promo";
        public static final String GET_PROMO_DETAILS = "/get-promo-details/{code}";
        public static final String GET_ACTIVE_CAMPAIGNS = "/get-active-campaigns/{userId}";

        // Usage History & Summary
        public static final String GET_USAGE_HISTORY = "/get-usage-history/{userId}";
        public static final String GET_POINTS_PROMO_USAGE_HISTORY = "/points-promo-usage-history";
        public static final String GET_USAGE_SUMMARY = "/get-usage-summary/{userId}";
        public static final String CHECK_PROMO_ELIGIBILITY = "/check-eligibility/{userId}/{campaignId}";

        // Trip-specific Promo Operations
        public static final String GET_TRIP_APPLICABLE_PROMOS = "/get-trip-promos";
        public static final String CANCEL_APPLIED_PROMO = "/cancel-applied-promo/{usageId}";
        public static final String CONFIRM_PROMO_USAGE = "/confirm-promo-usage/{usageId}";
    }

    public static class PromoAdminController {
        public static final String ROOT_URL = API_BASE + "/promo-setup";

        // Discount Rules
        public static final String DISCOUNT_RULES = ROOT_URL + "/discount-rules";

        // User Segments
        public static final String USER_SEGMENTS = ROOT_URL + "/user-segments";
        public static final String ASSIGN_REMOVE_USER_TO_MULTIPLE_SEGMENTS = "/assign-remove-user-from-segments";
        public static final String ASSIGN_REMOVE_MULTIPLE_USERS_TO_SEGMENT = "/assign-remove-users-from-segment";

        // Promo Codes
        public static final String PROMO_CODES = ROOT_URL + "/promo-codes";
        public static final String SERVICE_CLASSES = ROOT_URL + "/service-classes/all";

        // Promotion Campaigns
        public static final String PROMO_CAMPAIGNS = ROOT_URL + "/promo-campaigns";
        public static final String GET_CAMPAIGNS = "/get-campaigns";
        public static final String GET_CAMPAIGN_BY_PID = "/{pId}";
        public static final String CREATE_OR_UPDATE_CAMPAIGN = "/create-or-update";
        public static final String UPDATE_CAMPAIGN = "/update-campaign/{id}";
        public static final String DELETE_CAMPAIGN = "/delete-campaign/{id}";
        public static final String CHANGE_CAMPAIGN_STATUS = "/change-campaign-status/{id}";
        public static final String PROMO_CAMPAIGNS_WITH_POINTS = "/points";

        // Users Management
        public static final String USERS_MANAGEMENT = ROOT_URL + "/users-management";
        public static final String UPLOAD_USER_SEGMENTS = "/upload-user-segments";
        public static final String ASSIGN_USER_TO_SEGMENT = "/assign-user-to-segment/{id}";

        // User Blacklist
        public static final String BLACKLIST_USERS = ROOT_URL + "/blacklist";

        // Metadata/Helper endpoints
        public static final String METADATA_URL = ROOT_URL + "/metadata";

        public static final String GET_DISCOUNT_TYPES = "/get-discount-types";
        public static final String GET_SEGMENT_TYPES = "/get-segment-types";
        public static final String GET_CAMPAIGN_METADATA = "/get-campaign-metadata";
        public static final String GET_SERVICE_TYPES = "/get-service-types";
        public static final String GET_CAMPAIGN_STATUSES = "/get-campaign-statuses";
        public static final String GET_PROMO_TYPES = "/get-promo-types";
    }

}
