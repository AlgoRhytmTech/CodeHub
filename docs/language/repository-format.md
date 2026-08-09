# CodeHub / MiniGit Repository Format

## 1. Purpose

This document defines how a MiniGit repository is organized on disk.

MiniGit uses the filesystem to store repository objects and version
control state.

MySQL stores CodeHub application metadata.

MySQL does not store MiniGit blobs, trees, commits, branches, or the
working tree.

---

## 2. Repository Storage

Each CodeHub repository has its own MiniGit storage directory.

The general structure is:

    storage/
        repositories/
            <repository-id>/

The `<repository-id>` identifies the CodeHub repository.

---

## 3. Repository Directory Structure

Inside a repository:

    <repository-id>/
        objects/
            blobs/
            trees/
            commits/

        refs/
            heads/
            tags/

        HEAD

        index

The working files are maintained separately as the repository working
tree.

---

## 4. Objects Directory

The `objects` directory stores persistent MiniGit objects.

Structure:

    objects/
        blobs/
        trees/
        commits/

### blobs

Contains Blob objects.

Blob objects represent file contents.

### trees

Contains Tree objects.

Tree objects represent directory snapshots.

### commits

Contains Commit objects.

Commit objects represent repository versions.

The object contents are the exact serialized bytes defined in
`object-format.md`.

---

## 5. Object Naming

Objects are identified by their SHA-256 hash.

The filename must be derived from the object's hash.

The implementation may divide the hash into directory prefixes to avoid
placing a very large number of files into a single filesystem directory.

Example:

    objects/
        blobs/
            ab/
                cdef123...

The exact prefix length must remain consistent throughout the MiniGit
implementation.

---

## 6. References

References are stored under:

    refs/

The two initial reference categories are:

    refs/
        heads/
        tags/

### Branches

Branches are stored under:

    refs/heads/

For example:

    refs/heads/main

The contents identify the commit currently pointed to by that branch.

A branch therefore points to a Commit object.

A branch does not contain the repository files itself.

---

## 7. HEAD

The `HEAD` file identifies the currently checked-out branch.

For example:

    ref: refs/heads/main

If the user checks out:

    feature/login

HEAD becomes:

    ref: refs/heads/feature/login

The normal relationship is:

    HEAD
      |
      v
    branch reference
      |
      v
    commit
      |
      v
    root tree
      |
      v
    files and directories

---

## 8. Index

The `index` represents the staging state.

The index is separate from:

- working tree
- branch
- commit
- object store

A logical index entry contains:

    path
    blobHash
    mode

The index must support operations equivalent to:

    add
    remove
    clear
    getEntries
    read
    write

The index representation must be deterministic.

---

## 9. Working Tree

The working tree contains the files that the developer is currently
working on.

The working tree is not a MiniGit object.

The basic flow is:

    Working Tree
          |
          | stage
          v
        Index
          |
          | commit
          v
        Tree
          |
          v
       Commit

---

## 10. Repository Initialization

When a repository is initialized, MiniGit must create the required
repository structure.

Conceptually:

    <repository-id>/
        objects/
            blobs/
            trees/
            commits/

        refs/
            heads/
            tags/

        HEAD

        index

Initialization must not create undocumented metadata files.

---

## 11. Initial Branch

The repository must have a default branch according to the application's
configured default branch policy.

The default branch is expected to be:

    main

The initial HEAD therefore points to:

    ref: refs/heads/main

If there is no initial commit yet, the branch may not have a commit
object until the first commit is created.

---

## 12. Opening an Existing Repository

Opening an existing repository must restore its persistent state.

The implementation reads:

    HEAD
    refs/
    objects/
    index

The repository must preserve:

- branches
- HEAD
- objects
- index
- commit history

after closing and reopening.

---

## 13. Repository and MySQL Boundary

MySQL stores CodeHub application metadata.

Examples:

    repository ID
    repository name
    description
    visibility
    owner
    storage path

MiniGit stores version-control data.

Examples:

    blobs
    trees
    commits
    branches
    references
    HEAD
    index
    working tree

The two systems must not be mixed.

---

## 14. Storage Path

The database repository record may contain the repository's storage path.

Example:

    repository ID: 42

    storage path:
    storage/repositories/42/

The application must never construct storage paths directly from an
untrusted browser-provided path.

Storage paths are controlled by the backend.

---

## 15. Path Security

All logical repository paths must be validated before being resolved
against the trusted repository storage root.

The implementation must reject:

    ../secret.txt

    ../../secret.txt

    /absolute/path.txt

    C:\absolute\path.txt

    nested/../../secret.txt

The resolved path must remain inside the trusted repository root.

`PathUtils` is the common utility responsible for this validation.

---

## 16. Repository Reopening Requirement

A repository must be reopenable.

The following sequence must preserve repository state:

    initialize repository
          |
          v
       write data
          |
          v
       close process
          |
          v
       reopen repository
          |
          v
    recover repository state

The recovered repository must contain the same objects, references,
HEAD state and index state that were persisted before shutdown.

---

## 17. Compatibility Rule

The repository format is persistent.

Changing:

- directory names
- object locations
- reference locations
- HEAD representation
- index representation
- object naming
- storage path rules

is a repository-format change.

Such a change requires:

1. updating this document;
2. updating repository initialization tests;
3. updating repository reopening tests;
4. updating storage tests;
5. reviewing compatibility with existing repositories.

No developer should silently change the repository layout.