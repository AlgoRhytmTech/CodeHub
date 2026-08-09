# CodeHub Database Design

## 1. Purpose

MySQL stores CodeHub application metadata and collaboration data.

MiniGit data is stored on the filesystem.

MySQL does not store:

- Blob objects
- Tree objects
- Commit objects
- Branch references
- HEAD
- Index
- Working tree files

The backend is responsible for coordinating MySQL and MiniGit.

---

## 2. Core Tables

The initial CodeHub database contains:

- users
- repositories
- repository_members
- pull_requests
- reviews
- comments
- issues
- labels
- issue_labels
- pull_request_labels
- milestones
- notifications
- activities

---

## 3. users

### Purpose

Stores CodeHub user accounts.

### Main fields

- `id`
- `username`
- `email`
- `password_hash`
- `display_name`
- `role`
- `enabled`
- `created_at`
- `updated_at`

### Rules

`username` must be unique.

`email` must be unique.

Passwords must only be stored as secure password hashes.

Plaintext passwords must never be stored.

### Used by

- authentication
- repository ownership
- repository membership
- pull requests
- reviews
- comments
- issues
- notifications
- activities

---

## 4. repositories

### Purpose

Stores repository metadata.

### Main fields

- `id`
- `name`
- `description`
- `visibility`
- `owner_id`
- `storage_path`
- `created_at`
- `updated_at`

### Rules

`owner_id` references `users.id`.

Repository name must be unique for a given owner.

Recommended constraint:

    UNIQUE(owner_id, name)

### Important

This table does not store repository files.

`storage_path` identifies the MiniGit filesystem repository.

---

## 5. repository_members

### Purpose

Stores users who have access to a repository.

### Main fields

- `id`
- `repository_id`
- `user_id`
- `role`
- `created_at`
- `updated_at`

### Rules

A user must not have multiple membership records for the same
repository.

Constraint:

    UNIQUE(repository_id, user_id)

### Roles

The initial repository permission model supports:

- OWNER
- MAINTAINER
- DEVELOPER
- REPORTER
- VIEWER

The service layer converts these roles into permissions.

Examples:

- READ
- WRITE
- CREATE_BRANCH
- CREATE_PULL_REQUEST
- REVIEW
- MERGE
- MANAGE_SETTINGS
- DELETE

---

## 6. pull_requests

### Purpose

Stores pull-request workflow information.

### Main fields

- `id`
- `repository_id`
- `author_id`
- `source_branch`
- `target_branch`
- `title`
- `description`
- `status`
- `created_at`
- `updated_at`
- `merged_at`

### Status

Initial states include:

- OPEN
- APPROVED
- CHANGES_REQUESTED
- MERGED
- CLOSED

### Important

The database stores the pull-request workflow.

MiniGit remains responsible for the actual branch state.

Before creating a pull request, the backend must verify that both the
source and target branches exist.

---

## 7. reviews

### Purpose

Stores reviews submitted against pull requests.

### Main fields

- `id`
- `pull_request_id`
- `reviewer_id`
- `status`
- `body`
- `created_at`
- `updated_at`

### Review statuses

- APPROVED
- REQUEST_CHANGES
- COMMENTED

### Rules

The reviewer identity comes from the authenticated security context.

The browser must not be trusted to decide who the reviewer is.

---

## 8. comments

### Purpose

Stores pull-request discussion and review comments.

### Main fields

- `id`
- `pull_request_id`
- `review_id`
- `author_id`
- `file_path`
- `commit_hash`
- `line_number`
- `body`
- `created_at`
- `updated_at`

### Ordinary comment

For an ordinary PR comment:

- `file_path` may be null
- `commit_hash` may be null
- `line_number` may be null

### Line-level comment

For a line-level review comment:

- `file_path` identifies the file
- `commit_hash` identifies the reviewed revision
- `line_number` identifies the line

---

## 9. issues

### Purpose

Stores repository issues.

### Main fields

- `id`
- `repository_id`
- `author_id`
- `title`
- `description`
- `status`
- `assignee_id`
- `milestone_id`
- `created_at`
- `updated_at`

### Status

Initial issue states:

- OPEN
- CLOSED

### Relationships

`repository_id` references the repository.

`author_id` references the user who created the issue.

`assignee_id` optionally references the assigned user.

`milestone_id` optionally references a milestone.

---

## 10. labels

### Purpose

Stores repository-specific labels.

Examples:

- bug
- enhancement
- documentation
- security
- backend
- frontend

### Main fields

- `id`
- `repository_id`
- `name`
- `description`
- `created_at`

### Rules

A repository cannot have two labels with the same name.

Constraint:

    UNIQUE(repository_id, name)

---

## 11. issue_labels

### Purpose

Many-to-many relationship between issues and labels.

### Fields

- `issue_id`
- `label_id`

### Primary key

Use the combined key:

    PRIMARY KEY(issue_id, label_id)

---

## 12. pull_request_labels

### Purpose

Many-to-many relationship between pull requests and labels.

### Fields

- `pull_request_id`
- `label_id`

### Primary key

Use:

    PRIMARY KEY(pull_request_id, label_id)

---

## 13. milestones

### Purpose

Groups repository issues into a larger development objective.

### Main fields

- `id`
- `repository_id`
- `name`
- `description`
- `due_date`
- `created_at`
- `updated_at`

### Rules

A milestone belongs to one repository.

Deleting a milestone must not automatically delete its issues.

---

## 14. notifications

### Purpose

Stores durable notifications for users.

### Main fields

- `id`
- `user_id`
- `type`
- `target_type`
- `target_id`
- `message`
- `is_read`
- `created_at`

### Examples

Notification types may include:

- PULL_REQUEST_CREATED
- REVIEW_REQUESTED
- REVIEW_SUBMITTED
- PULL_REQUEST_MERGED
- ISSUE_ASSIGNED
- COMMENT
- MENTION

The exact notification catalogue may expand in later phases.

---

## 15. activities

### Purpose

Stores repository activity history.

### Main fields

- `id`
- `actor_id`
- `repository_id`
- `event_type`
- `target_id`
- `metadata`
- `timestamp`

### Examples

Activities may represent:

- repository created
- commit pushed
- pull request opened
- pull request approved
- pull request merged
- issue created
- issue closed

---

## 16. Main Relationships

The important relationships are:

    users
      |
      +---- repositories.owner_id
      |
      +---- repository_members.user_id
      |
      +---- pull_requests.author_id
      |
      +---- reviews.reviewer_id
      |
      +---- comments.author_id
      |
      +---- issues.author_id
      |
      +---- issues.assignee_id
      |
      +---- notifications.user_id
      |
      +---- activities.actor_id

    repositories
      |
      +---- repository_members.repository_id
      |
      +---- pull_requests.repository_id
      |
      +---- issues.repository_id
      |
      +---- labels.repository_id
      |
      +---- milestones.repository_id
      |
      +---- activities.repository_id

    pull_requests
      |
      +---- reviews.pull_request_id
      |
      +---- comments.pull_request_id
      |
      +---- pull_request_labels.pull_request_id

    issues
      |
      +---- issue_labels.issue_id

    labels
      |
      +---- issue_labels.label_id
      |
      +---- pull_request_labels.label_id

    milestones
      |
      +---- issues.milestone_id

---

## 17. MySQL and MiniGit Boundary

MySQL owns application metadata.

MiniGit owns version-control data.

### MySQL

Stores:

- users
- repositories
- memberships
- pull requests
- reviews
- comments
- issues
- labels
- milestones
- notifications
- activities

### MiniGit

Stores:

- blobs
- trees
- commits
- branches
- references
- HEAD
- index
- working tree

Do not create JPA entities for MiniGit objects.

---

## 18. Repository Creation

Repository creation crosses both persistence systems.

The backend workflow is:

1. Authenticate the user.
2. Validate the repository name.
3. Check repository permissions.
4. Allocate the repository ID/storage location.
5. Initialize the MiniGit repository.
6. Persist repository metadata.
7. Create the owner membership.
8. Create required initial activity.
9. Return the repository response.

If database persistence fails after filesystem initialization, the backend
must safely clean up the newly created filesystem repository when possible.

---

## 19. Pull Request Creation

The backend workflow is:

1. Authenticate the user.
2. Check repository access.
3. Validate the source branch.
4. Validate the target branch.
5. Validate the request fields.
6. Create the pull-request record.
7. Create required activity/notification records.
8. Return the pull-request response.

MiniGit remains the authority for branch existence and branch state.

---

## 20. Indexes

Important indexes include:

    UNIQUE users(username)

    UNIQUE users(email)

    UNIQUE repositories(owner_id, name)

    UNIQUE repository_members(repository_id, user_id)

    INDEX repository_members(user_id)

    INDEX pull_requests(repository_id, status)

    INDEX reviews(pull_request_id)

    INDEX comments(pull_request_id)

    INDEX issues(repository_id, status)

    INDEX notifications(user_id, is_read, created_at)

    INDEX activities(repository_id, timestamp)

Indexes may be expanded when actual query patterns are known.

---

## 21. Deletion Rules

Deletion must preserve important historical information.

A user with historical repository activity should normally be disabled
rather than physically removed.

Deleting a milestone must not delete its issues.

Deleting a label must remove its relationship rows safely.

Deleting a repository must coordinate:

    MySQL repository data
          +
    MiniGit repository storage

The backend must not leave an orphaned MiniGit repository when safe
cleanup is possible.

---

## 22. Database Migrations

The database schema is managed through Flyway.

Developers must not manually modify the shared schema.

A schema change is introduced through a new migration.

Example:

    V1__initial_schema.sql
    V2__authentication.sql
    V3__repositories.sql
    V4__pull_requests.sql

Migration files are committed to Git.

Once a migration has been applied to a shared database, it must not be
silently edited.

Create a new migration for a new schema change.

---

## 23. Entity and API Boundary

JPA entities are internal backend objects.

They must not be returned directly from controllers.

Controllers return DTOs such as:

- UserResponse
- RepositoryResponse
- PullRequestResponse
- ReviewResponse
- CommentResponse
- IssueResponse
- NotificationResponse

This prevents database implementation details from becoming part of the
frontend API contract.

---

## 24. Database Design Change Rule

Changing:

- table names
- column names
- column types
- constraints
- relationships
- indexes
- enum values

is a database contract change.

The developer must:

1. create/update the Flyway migration;
2. update this document;
3. update affected entities;
4. update repositories/services;
5. update affected DTOs/controllers;
6. update tests;
7. verify the migration on a clean database.

No developer should silently modify the database contract.