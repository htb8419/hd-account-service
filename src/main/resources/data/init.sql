insert into TENANT(UID, NAME)
VALUES (random_uuid(), 'test');

insert into ROLE (UID, NAME, DESCRIPTION, ENABLED)
VALUES (random_uuid(), 'TENANT_ADMIN', 'tenant admin', true),
       (random_uuid(), 'EXPERT', 'expert', true);