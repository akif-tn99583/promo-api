package com.technonext.promo_engine.util;

public class MessageConstants {
    public static class PromoUsageController {
        public static final String PROMO_DATA_FETCHED = "Promo data fetched successfully";
        public static final String PROMO_CODE_APPLIED = "Promo code applied successfully";
    }
    public static class DiscountRule {
        public static final String DISCOUNT_RULES_FETCHED = "Discount rules fetched successfully";
        public static final String DISCOUNT_RULE_FETCHED = "Discount rule fetched successfully";
        public static final String DISCOUNT_RULE_CREATED = "Discount rule created successfully";
        public static final String DISCOUNT_RULE_UPDATED = "Discount rule updated successfully";
        public static final String DISCOUNT_RULE_DELETED = "Discount rule deleted successfully";
    }
    public static class PromoCode {
        public static final String PROMO_CODES_FETCHED = "Promo codes fetched successfully";
        public static final String PROMO_CODE_FETCHED = "Promo code fetched successfully";
        public static final String PROMO_CODE_CREATED = "Promo code created successfully";
        public static final String PROMO_CODES_GENERATED = "Promo codes generated successfully";
        public static final String PROMO_CODE_UPDATED = "Promo code updated successfully";
        public static final String PROMO_CODE_DEACTIVATED = "Promo code deactivated successfully";
        public static final String USED_PROMO_CODES = "Fetched Used Promo codes successfully";
    }

    public static class UserSegment {
        public static final String USER_SEGMENTS_FETCHED = "User segments fetched successfully";
        public static final String USER_SEGMENT_FETCHED = "User segment fetched successfully";
        public static final String USER_SEGMENT_CREATED = "User segment created successfully";
        public static final String USER_SEGMENT_UPDATED = "User segment updated successfully";
        public static final String USER_SEGMENT_DELETED = "User segment deleted successfully";
        public static final String USER_SEGMENT_COUNT_FETCHED = "User segment count fetched successfully";
        public static final String USER_SEGMENT_USERS_FETCHED = "Users from User segment fetched successfully";
    }
    public static class BlackListUserController {
        public static final String USER_BLACKLISTED = "User has been successfully blacklisted";
        public static final String USER_REMOVED_FROM_BLACKLIST = "User has been successfully removed from blacklist";
        public static final String USER_BLACKLIST_UPDATED = "User's blacklist entry has been successfully updated";
        public static final String USER_ALREADY_BLACKLISTED = "User is already blacklisted";
        public static final String BLACKLIST_ENTRY_NOT_FOUND = "Blacklist entry not found";
        public static final String BLACKLIST_USERS = "Fetched blacklisted users successfully";
        public static final String BLACKLIST_STATUS = "Fetched user's blacklist status successfully";
        public static final String UPLOADED_SAMPLE_BLACKLIST_FILE = "Uploaded blacklist sample file successfully";
        public static final String UPLOADED_BLACKLIST_FILE = "Uploaded blacklist file successfully";
    }
    public static class MetaDataController {

        public static final String DISCOUNT_TYPES_FETCHED = "Discount types fetched successfully";
        public static final String SEGMENT_TYPES_FETCHED = "Segment types fetched successfully";
        public static final String CAMPAIGN_METADATA_FETCHED = "Campaign metadata fetched successfully";
        public static final String PROMO_TYPES_FETCHED = "Promo types fetched successfully";
        public static final String CAMPAIGN_STATUSES_FETCHED = "Campaign statuses fetched successfully";
        public static final String SERVICE_TYPES_FETCHED = "Service types fetched successfully";

        public static final String METADATA_FETCH_FAILED = "Failed to fetch metadata. Please try again later.";

    }
    public static class UsersManagementController {
        public static final String ASSIGNED_USER_TO_SEGMENTS = "Assigned user to segment successfully";
        public static final String REMOVED_USER_FROM_SEGMENTS = "Removed user from segment successfully";
        public static final String MODIFIED_USER_SEGMENTS = "Changed user segment successfully";
        public static final String SEARCHED_USERS = "Searched users successfully";
        public static final String UPLOADED_USER_SEGMENTS = "Uploaded user segments successfully";
        public static final String UPLOADED_SAMPLE_SEGMENT_FILE = "Uploaded user segments sample file successfully";
    }

    public static class PromoCampaignController {
        public static final String CAMPAIGN_CREATED = "Campaign created successfully";
        public static final String CAMPAIGN_UPDATED = "Campaign updated successfully";
        public static final String CAMPAIGN_DELETED = "Campaign deleted successfully";
        public static final String CAMPAIGN_FETCHED = "Campaign fetched successfully";
        public static final String CAMPAIGN_LIST_FETCHED = "Campaign list fetched successfully";
        public static final String CAMPAIGN_LIST_FETCHED_WITH_POINTS = "Campaign list fetched with points successfully";


    }

    public static class CampaignServiceClassController {
        public static final String SERVICE_CLASSES_FETCHED = "Service classes fetched successfully";


    }
}
