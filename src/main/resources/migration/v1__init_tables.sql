create table if not exists tenant
(
    id   integer auto_increment
        constraint tenant_pk primary key,
    uid uuid not null default random_uuid(),
    name varchar(60) not null
);

create table if not exists team
(
    id        integer auto_increment
        constraint team_pk primary key,
    uid uuid not null default random_uuid(),
    name      varchar(60) not null,
    enabled   boolean     not null default true,
    tenant_id integer     not null
        constraint team__tenant_fk references tenant
);

create table if not exists app_user
(
    id        integer auto_increment
        constraint app_user_pk primary key,
    uid uuid not null default random_uuid(),
    username  varchar(60) not null
        constraint user_username_uk unique,
    password varchar(255) ,
    full_name varchar(60) not null,
    enabled   boolean     not null default true,
    tenant_id integer     not null
        constraint user__tenant_fk references tenant
);

create table if not exists role
(
    id          integer auto_increment
        constraint role_pk primary key,
    uid uuid not null default random_uuid(),
    name        varchar(60) not null
        constraint roe_name_uk unique,
    description varchar(60) not null,
    enabled     boolean     not null default true
);

create table if not exists user_role
(
    user_id integer,
    role_id integer
);

create table if not exists team_member
(
    id         integer auto_increment
        constraint team_member_pk primary key,
    uid uuid not null default random_uuid(),
    team_id    integer   not null
        constraint team_member__team_fk references team,
    user_id    integer   not null
        constraint team_member__user_fk references app_user,
    active     boolean   not null default true,
    start_date timestamp not null default localtimestamp,
    end_date   timestamp
);