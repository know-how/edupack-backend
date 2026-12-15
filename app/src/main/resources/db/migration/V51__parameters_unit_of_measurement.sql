-- ============================================================================
-- Edupack ERP - V51: Shared Units of Measurement parameter
-- ============================================================================
-- Central unit-of-measurement master managed from Parameters and shared by
-- other modules (e.g. procurement requisition lines).

CREATE TABLE IF NOT EXISTS public.unit_of_measurement (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    code                character varying(32) NOT NULL,
    name                character varying(120) NOT NULL,
    symbol              character varying(16),
    description         character varying(500),
    CONSTRAINT ux_unit_of_measurement_code UNIQUE (code)
);

CREATE INDEX IF NOT EXISTS ix_unit_of_measurement_name
    ON public.unit_of_measurement (name);

INSERT INTO public.unit_of_measurement (code, name, symbol, active, deleted)
VALUES
    ('EA', 'Each', 'ea', true, false),
    ('PCS', 'Piece', 'pcs', true, false),
    ('PK', 'Pack', 'pk', true, false),
    ('BOX', 'Box', 'box', true, false),
    ('SET', 'Set', 'set', true, false),
    ('PAIR', 'Pair', 'pair', true, false),
    ('KG', 'Kilogram', 'kg', true, false),
    ('G', 'Gram', 'g', true, false),
    ('TON', 'Tonne', 't', true, false),
    ('L', 'Litre', 'L', true, false),
    ('ML', 'Millilitre', 'ml', true, false),
    ('M', 'Metre', 'm', true, false),
    ('CM', 'Centimetre', 'cm', true, false),
    ('ROLL', 'Roll', 'roll', true, false),
    ('REAM', 'Ream', 'ream', true, false),
    ('SHEET', 'Sheet', 'sheet', true, false),
    ('BAG', 'Bag', 'bag', true, false),
    ('HR', 'Hour', 'hr', true, false),
    ('DAY', 'Day', 'day', true, false),
    ('MONTH', 'Month', 'month', true, false)
ON CONFLICT (code) DO NOTHING;
