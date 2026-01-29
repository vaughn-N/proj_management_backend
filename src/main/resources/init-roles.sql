-- Role Initialization Script
-- Run this script once after database creation to seed default roles
-- These roles are referenced by the application on user registration

-- Insert USER role (default for new registrations)
INSERT INTO roles (id, name, description, is_active, created_at, updated_at)
VALUES (
  gen_random_uuid(),
  'USER',
  'Standard user role with basic project and ticket access',
  true,
  NOW(),
  NOW()
) ON CONFLICT (name) DO NOTHING;

-- Insert ADMIN role (for system administrators)
INSERT INTO roles (id, name, description, is_active, created_at, updated_at)
VALUES (
  gen_random_uuid(),
  'ADMIN',
  'Administrator with full system access',
  true,
  NOW(),
  NOW()
) ON CONFLICT (name) DO NOTHING;

-- Insert TEAM_LEAD role (for team managers)
INSERT INTO roles (id, name, description, is_active, created_at, updated_at)
VALUES (
  gen_random_uuid(),
  'TEAM_LEAD',
  'Team lead with team and project management permissions',
  true,
  NOW(),
  NOW()
) ON CONFLICT (name) DO NOTHING;

-- Insert PROJECT_MANAGER role
INSERT INTO roles (id, name, description, is_active, created_at, updated_at)
VALUES (
  gen_random_uuid(),
  'PROJECT_MANAGER',
  'Project manager with project and ticket management permissions',
  true,
  NOW(),
  NOW()
) ON CONFLICT (name) DO NOTHING;

-- Verify insertion
SELECT id, name, description, is_active FROM roles WHERE name IN ('USER', 'ADMIN', 'TEAM_LEAD', 'PROJECT_MANAGER');
