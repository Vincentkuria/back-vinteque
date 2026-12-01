
----- for Turent Web ------------------------

------ investors and partners message submissions ------
CREATE TABLE partners (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

-- Contact information
  name VARCHAR(150) NOT NULL,
  email VARCHAR(255) NOT NULL,
  organisation VARCHAR(200) NOT NULL,

-- Enquiry details
  interest VARCHAR(100) NOT NULL,
  message TEXT NOT NULL,

-- Consent
  consent BOOLEAN NOT NULL DEFAULT FALSE,
  consent_at TIMESTAMPTZ,

-- Admin management
  status VARCHAR(20) NOT NULL DEFAULT 'unread'
      CHECK (status IN ('read', 'unread')),

  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

  CONSTRAINT partner_consent_required
      CHECK (consent = TRUE),

  CONSTRAINT partner_consent_timestamp_required
      CHECK (consent_at IS NOT NULL)
);

CREATE INDEX idx_partners_status
    ON partners(status);

CREATE INDEX idx_partners_created_at
    ON partners(created_at DESC);

CREATE INDEX idx_partners_email
    ON partners(email);



----- Early access submissions ----------------
CREATE TABLE early_access_submissions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

-- Contact information
  full_name VARCHAR(150) NOT NULL,
  email VARCHAR(255) NOT NULL,
  phone VARCHAR(30),

-- Location
  city VARCHAR(100) NOT NULL,
  county VARCHAR(100) NOT NULL,

-- User classification
  role VARCHAR(30) NOT NULL
      CHECK (role IN ('landlord', 'agent', 'tenant')),

-- Current rental management approach
  management_method VARCHAR(100) NOT NULL,

-- Multiple selected improvement areas
  improvement_areas JSONB NOT NULL DEFAULT '[]'::JSONB,

-- Additional information
  notes TEXT,

-- Consent
  consent BOOLEAN NOT NULL DEFAULT FALSE,
  consent_at TIMESTAMPTZ,

-- Optional research participation
  research_consent BOOLEAN NOT NULL DEFAULT FALSE,
  research_consent_at TIMESTAMPTZ,

-- Admin management
  status VARCHAR(20) NOT NULL DEFAULT 'unread'
      CHECK (status IN ('read', 'unread')),

  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

  CONSTRAINT early_access_consent_required
      CHECK (consent = TRUE),

  CONSTRAINT early_access_consent_timestamp_required
      CHECK (consent_at IS NOT NULL),

  CONSTRAINT improvement_areas_array
      CHECK (jsonb_typeof(improvement_areas) = 'array'),

  CONSTRAINT research_consent_timestamp
      CHECK (
          (research_consent = TRUE AND research_consent_at IS NOT NULL)
              OR
          (research_consent = FALSE AND research_consent_at IS NULL)
          )
);

-- Early access
CREATE INDEX idx_early_access_status
    ON early_access_submissions(status);

CREATE INDEX idx_early_access_created_at
    ON early_access_submissions(created_at DESC);

CREATE INDEX idx_early_access_email
    ON early_access_submissions(email);

CREATE INDEX idx_early_access_role
    ON early_access_submissions(role);

CREATE INDEX idx_early_access_improvement_areas
    ON early_access_submissions USING GIN(improvement_areas);



