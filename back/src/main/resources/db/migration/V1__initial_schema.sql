-- Schéma initial : niveaux, matières, lieux, bénévoles, créneaux et réservations.
-- Les tables sont créées dans l'ordre des dépendances (une clé étrangère
-- ne peut pointer que vers une table déjà créée).

CREATE TABLE level
(
    id            uuid        NOT NULL DEFAULT gen_random_uuid(),
    name          varchar(50) NOT NULL,
    display_order integer     NOT NULL,
    CONSTRAINT pk_level PRIMARY KEY (id),
    CONSTRAINT uq_level_name UNIQUE (name)
);

CREATE TABLE subject
(
    id   uuid         NOT NULL DEFAULT gen_random_uuid(),
    name varchar(100) NOT NULL,
    CONSTRAINT pk_subject PRIMARY KEY (id),
    CONSTRAINT uq_subject_name UNIQUE (name)
);

CREATE TABLE location
(
    id          uuid         NOT NULL DEFAULT gen_random_uuid(),
    name        varchar(100) NOT NULL,
    address     varchar(255) NOT NULL,
    postal_code varchar(10)  NOT NULL,
    city        varchar(100) NOT NULL,
    active      boolean      NOT NULL DEFAULT true,
    CONSTRAINT pk_location PRIMARY KEY (id),
    CONSTRAINT uq_location_name UNIQUE (name)
);

CREATE TABLE volunteer
(
    id         uuid         NOT NULL DEFAULT gen_random_uuid(),
    first_name varchar(100) NOT NULL,
    last_name  varchar(100) NOT NULL,
    email      varchar(320) NOT NULL,
    active     boolean      NOT NULL DEFAULT true,
    created_at timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT pk_volunteer PRIMARY KEY (id),
    CONSTRAINT uq_volunteer_email UNIQUE (email)
);

-- Ce qu'un bénévole peut enseigner : un couple niveau + matière par ligne.
CREATE TABLE volunteer_skill
(
    volunteer_id uuid NOT NULL,
    level_id     uuid NOT NULL,
    subject_id   uuid NOT NULL,
    CONSTRAINT pk_volunteer_skill PRIMARY KEY (volunteer_id, level_id, subject_id),
    CONSTRAINT fk_volunteer_skill_volunteer FOREIGN KEY (volunteer_id) REFERENCES volunteer (id) ON DELETE CASCADE,
    CONSTRAINT fk_volunteer_skill_level FOREIGN KEY (level_id) REFERENCES level (id),
    CONSTRAINT fk_volunteer_skill_subject FOREIGN KEY (subject_id) REFERENCES subject (id)
);

-- Créneau proposé par un bénévole. Sans lieu (location_id vide) = visio.
CREATE TABLE availability
(
    id           uuid        NOT NULL DEFAULT gen_random_uuid(),
    volunteer_id uuid        NOT NULL,
    start_at     timestamptz NOT NULL,
    end_at       timestamptz NOT NULL,
    location_id  uuid,
    active       boolean     NOT NULL DEFAULT true,
    created_at   timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_availability PRIMARY KEY (id),
    CONSTRAINT fk_availability_volunteer FOREIGN KEY (volunteer_id) REFERENCES volunteer (id) ON DELETE CASCADE,
    CONSTRAINT fk_availability_location FOREIGN KEY (location_id) REFERENCES location (id),
    CONSTRAINT chk_availability_end_after_start CHECK (end_at > start_at)
);

-- Les jetons ne sont jamais stockés en clair : seulement leur empreinte SHA-256 (64 caractères hexadécimaux).
CREATE TABLE reservation
(
    id                          uuid         NOT NULL DEFAULT gen_random_uuid(),
    availability_id             uuid         NOT NULL,
    level_id                    uuid         NOT NULL,
    subject_id                  uuid         NOT NULL,
    status                      varchar(20)  NOT NULL DEFAULT 'PENDING',
    is_adult                    boolean      NOT NULL,
    first_name                  varchar(100) NOT NULL,
    email                       varchar(320) NOT NULL,
    consent_at                  timestamptz  NOT NULL,
    validation_token_hash       varchar(64)  NOT NULL,
    validation_expires_at       timestamptz  NOT NULL,
    parent_cancel_token_hash    varchar(64)  NOT NULL,
    volunteer_cancel_token_hash varchar(64)  NOT NULL,
    created_at                  timestamptz  NOT NULL DEFAULT now(),
    confirmed_at                timestamptz,
    cancelled_at                timestamptz,
    cancelled_by                varchar(20),
    CONSTRAINT pk_reservation PRIMARY KEY (id),
    CONSTRAINT fk_reservation_availability FOREIGN KEY (availability_id) REFERENCES availability (id),
    CONSTRAINT fk_reservation_level FOREIGN KEY (level_id) REFERENCES level (id),
    CONSTRAINT fk_reservation_subject FOREIGN KEY (subject_id) REFERENCES subject (id),
    CONSTRAINT uq_reservation_validation_token UNIQUE (validation_token_hash),
    CONSTRAINT uq_reservation_parent_cancel_token UNIQUE (parent_cancel_token_hash),
    CONSTRAINT uq_reservation_volunteer_cancel_token UNIQUE (volunteer_cancel_token_hash),
    CONSTRAINT chk_reservation_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED')),
    CONSTRAINT chk_reservation_cancelled_by CHECK (cancelled_by IN ('PARENT', 'VOLUNTEER'))
);

-- Une seule réservation active par créneau : protège contre la double réservation,
-- même si deux parents valident en même temps. Les réservations annulées ou expirées
-- ne comptent pas, pour que le créneau puisse être réservé à nouveau.
CREATE UNIQUE INDEX uq_reservation_active_availability
    ON reservation (availability_id)
    WHERE status IN ('PENDING', 'CONFIRMED');

-- Recherche des créneaux par période et par bénévole.
CREATE INDEX idx_availability_start_at ON availability (start_at);
CREATE INDEX idx_availability_volunteer_id ON availability (volunteer_id);
