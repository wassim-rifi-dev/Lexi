
-- User
CREATE TABLE IF NOT EXISTS users(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    reference_language VARCHAR(10) NOT NULL CHECK (reference_language IN ('FRENCH', 'ENGLISH', 'ARABIC')),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION' CHECK (status IN ('PENDING_VERIFICATION', 'ACTIVE', 'SUSPENDED', 'BANNED', 'DELETION_PENDING')),
    role VARCHAR(30) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    onboarding_step INTEGER NOT NULL DEFAULT 0 CHECK (onboarding_step >= 0),
    terms_accepted_at TIMESTAMPTZ,
    deletion_requested_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- EmailVerificationToken
CREATE TABLE IF NOT EXISTS email_verification_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CHECK (expires_at > created_at)
);

-- Avatar
CREATE TABLE IF NOT EXISTS avatars (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    source VARCHAR(20) NOT NULL CHECK (source IN ('GALLERY', 'UPLOADED')),
    gallery_key VARCHAR(100),
    image_url VARCHAR(500),
    updated_at TIMESTAMPTZ   NOT NULL DEFAULT now(),

    CHECK (
        (source = 'GALLERY'  AND gallery_key IS NOT NULL AND image_url IS NULL) OR
        (source = 'UPLOADED' AND image_url  IS NOT NULL AND gallery_key IS NULL)
    )
);

-- Gamification
CREATE TABLE IF NOT EXISTS gamification (
    user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    total_xp BIGINT NOT NULL DEFAULT 0 CHECK (total_xp >= 0),
    account_level INTEGER NOT NULL DEFAULT 1 CHECK (account_level >= 1),
    current_streak INTEGER NOT NULL DEFAULT 0 CHECK (current_streak >= 0),
    longest_streak INTEGER NOT NULL DEFAULT 0 CHECK (longest_streak >= 0),
    last_active_date  DATE,

    CHECK (longest_streak >= current_streak)
);

-- ExternalIdentity
CREATE TABLE IF NOT EXISTS external_identities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider VARCHAR(20) NOT NULL CHECK (provider IN ('GOOGLE')),
    provider_subject VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    linked_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    UNIQUE (provider, provider_subject),
    UNIQUE (user_id, provider)
);

-- RefreshToken
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at TIMESTAMPTZ,

    CHECK (expires_at > created_at),
    CHECK (revoked = (revoked_at IS NOT NULL))
);

-- OneTimeToken
CREATE TABLE IF NOT EXISTS one_time_token (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(30) NOT NULL CHECK (type IN ('EMAIL_VERIFICATION', 'PASSWORD_RESET')),
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ   NOT NULL,
    used_at TIMESTAMPTZ
);

-- Unit
CREATE TABLE IF NOT EXISTS units (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    language VARCHAR(10) NOT NULL CHECK (language IN ('FRENCH', 'ENGLISH', 'ARABIC')),
    cefr_level VARCHAR(2) NOT NULL CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    ordinal INTEGER NOT NULL CHECK (ordinal >= 1),
    title VARCHAR(200) NOT NULL,
    theme VARCHAR(100) NOT NULL,

    UNIQUE (language, cefr_level, ordinal)
);

-- LearningObjective
CREATE TABLE IF NOT EXISTS learning_objectives (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    unit_id UUID NOT NULL REFERENCES units(id) ON DELETE RESTRICT,
    code VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    skill VARCHAR(20) NOT NULL CHECK (skill IN ('VOCABULARY', 'GRAMMAR', 'READING', 'WRITING', 'TRANSLATION')),
    generation_hints JSONB NOT NULL DEFAULT '{}'::jsonb
);

-- AiRequest
CREATE TABLE IF NOT EXISTS ai_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    task VARCHAR(30) NOT NULL CHECK (task IN ('GENERATE_EXERCISES', 'GRADE_ANSWER', 'MODERATE_TEXT', 'ASSESS_USER_LEVEL')),
    input_tokens INTEGER NOT NULL DEFAULT 0 CHECK (input_tokens >= 0),
    output_tokens INTEGER NOT NULL DEFAULT 0 CHECK (output_tokens >= 0),
    cost_usd NUMERIC(12, 6) NOT NULL DEFAULT 0 CHECK (cost_usd >= 0),
    status VARCHAR(20) NOT NULL CHECK (status IN ('SUCCESS', 'INVALID_OUTPUT', 'TIMEOUT', 'ERROR')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Exercises
CREATE TABLE IF NOT EXISTS exercises (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learning_objective_id UUID NOT NULL REFERENCES learning_objectives(id) ON DELETE RESTRICT,
    ai_request_id UUID REFERENCES ai_requests(id) ON DELETE SET NULL,
    type VARCHAR(30) NOT NULL CHECK (type IN (
        'QCM', 'TRUE_FALSE', 'MATCHING', 'WORD_ORDER', 'FILL_IN_BLANK',
        'TRANSLATION', 'ERROR_CORRECTION', 'READING_COMPREHENSION'
    )),
    payload JSONB NOT NULL,
    reference_language VARCHAR(10) NOT NULL CHECK (reference_language IN ('FRENCH', 'ENGLISH', 'ARABIC')),
    target_language VARCHAR(10) NOT NULL CHECK (target_language IN ('FRENCH', 'ENGLISH', 'ARABIC')),
    cefr_level VARCHAR(2) NOT NULL CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    difficulty INTEGER NOT NULL CHECK (difficulty BETWEEN 1 AND 5),
    explanation TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'REPORTED', 'RETRACTED')),

    CHECK (reference_language <> target_language),
    CHECK (jsonb_typeof(payload) = 'object')
);

-- Reports
CREATE TABLE IF NOT EXISTS reports (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    exercise_id UUID NOT NULL REFERENCES exercises(id) ON DELETE CASCADE,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'RESOLVED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    resolved_at TIMESTAMPTZ,

    CHECK ((status = 'OPEN') = (resolved_at IS NULL)),
    CHECK (resolved_at IS NULL OR resolved_at >= created_at)
);

-- LearningLanguage
CREATE TABLE IF NOT EXISTS learning_languages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_language VARCHAR(10) NOT NULL CHECK (target_language IN ('FRENCH', 'ENGLISH', 'ARABIC')),
    cefr_level VARCHAR(2) NOT NULL DEFAULT 'A1' CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    consecutive_good_sessions INTEGER NOT NULL DEFAULT 0 CHECK (consecutive_good_sessions >= 0),
    consecutive_bad_sessions INTEGER NOT NULL DEFAULT 0 CHECK (consecutive_bad_sessions >= 0),
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    UNIQUE (user_id, target_language)
);

-- SkillScores
CREATE TABLE IF NOT EXISTS skill_scores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learning_language_id UUID NOT NULL REFERENCES learning_languages(id) ON DELETE CASCADE,
    skill VARCHAR(20) NOT NULL CHECK (skill IN ('VOCABULARY', 'GRAMMAR', 'READING', 'WRITING', 'TRANSLATION')),
    score DOUBLE PRECISION NOT NULL DEFAULT 0 CHECK (score BETWEEN 0 AND 100),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    UNIQUE (learning_language_id, skill)
);

-- Flashcard
CREATE TABLE IF NOT EXISTS flashcards (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learning_language_id UUID NOT NULL REFERENCES learning_languages(id) ON DELETE CASCADE,
    source_exercise_id UUID REFERENCES exercises(id) ON DELETE SET NULL,
    word VARCHAR(200) NOT NULL,
    translation VARCHAR(200) NOT NULL,
    definition TEXT,
    example TEXT,
    context_sentence TEXT,
    cefr_level VARCHAR(2) NOT NULL CHECK (cefr_level IN ('A1', 'A2', 'B1', 'B2', 'C1', 'C2')),
    state VARCHAR(20) NOT NULL DEFAULT 'NEW' CHECK (state IN ('NEW', 'LEARNING', 'REVIEW', 'MASTERED', 'SUSPENDED')),
    ease VARCHAR(10) CHECK (ease IN ('AGAIN', 'GOOD', 'EASY')),
    interval_days INTEGER NOT NULL DEFAULT 0 CHECK (interval_days >= 0),
    due_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    lapses INTEGER NOT NULL DEFAULT 0 CHECK (lapses >= 0),
    last_reviewed_at TIMESTAMPTZ,

    UNIQUE (learning_language_id, word),
    CHECK ((state = 'NEW') = (last_reviewed_at IS NULL))
);

-- LearningSession
CREATE TABLE IF NOT EXISTS learning_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    learning_language_id UUID NOT NULL REFERENCES learning_languages(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('DAILY', 'PLACEMENT_TEST')),
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS' CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'ABANDONED')),
    score DOUBLE PRECISION NOT NULL DEFAULT 0 CHECK (score BETWEEN 0 AND 100),
    xp_earned INTEGER NOT NULL DEFAULT 0 CHECK (xp_earned >= 0),
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ,

    CHECK (completed_at IS NULL OR completed_at >= started_at),
    CHECK (status <> 'IN_PROGRESS' OR completed_at IS NULL),
    CHECK (status <> 'COMPLETED'   OR completed_at IS NOT NULL)
);

-- SessionExercise
CREATE TABLE IF NOT EXISTS session_exercises (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES learning_sessions(id) ON DELETE CASCADE,
    exercise_id UUID NOT NULL REFERENCES exercises(id) ON DELETE RESTRICT,
    position INTEGER NOT NULL CHECK (position >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ANSWERED', 'SKIPPED')),

    UNIQUE (session_id, position),
    UNIQUE (session_id, exercise_id)
);

-- ExerciseAttempt
CREATE TABLE IF NOT EXISTS exercise_attempts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_exercise_id UUID NOT NULL UNIQUE REFERENCES session_exercises(id) ON DELETE CASCADE,
    answer TEXT NOT NULL,
    result VARCHAR(20) NOT NULL CHECK (result IN ('CORRECT', 'PARTIAL', 'INCORRECT')),
    graded_by VARCHAR(20) NOT NULL CHECK (graded_by IN ('EXACT', 'FUZZY', 'AI')),
    error_tag VARCHAR(50),
    xp_awarded INTEGER NOT NULL DEFAULT 0 CHECK (xp_awarded >= 0),
    answered_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- UserObjectiveProgress
CREATE TABLE IF NOT EXISTS user_objective_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    learning_objective_id UUID NOT NULL REFERENCES learning_objectives(id) ON DELETE CASCADE,
    mastery INTEGER NOT NULL DEFAULT 0 CHECK (mastery BETWEEN 0 AND 100),
    attempt_count INTEGER NOT NULL DEFAULT 0 CHECK (attempt_count >= 0),
    correct_count INTEGER NOT NULL DEFAULT 0 CHECK (correct_count >= 0),
    last_practiced_at TIMESTAMPTZ,

    UNIQUE (user_id, learning_objective_id),
    CHECK (correct_count <= attempt_count),
    CHECK ((attempt_count = 0) = (last_practiced_at IS NULL))
);