create table orders (
    id         bigint generated always as identity primary key,
    sku        varchar(40)    not null,
    quantity   integer        not null check (quantity > 0),
    total      numeric(12, 2) not null,
    created_at timestamptz    not null
);
