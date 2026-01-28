
--- add new column conditions in the campaign table

alter table promotion_campaigns add column if not exists conditions text[];

