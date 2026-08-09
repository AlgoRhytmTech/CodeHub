# CodeHub / MiniGit Object Format

## 1. Purpose

This document defines the persistent object model and identity rules for MiniGit.

MiniGit stores three persistent object types:

1. Blob
2. Tree
3. Commit

MiniGit objects are stored in the filesystem-backed object store.

They are NOT stored as ordinary MySQL entities.

The fundamental relationship is:

Repository
|
+-- Branch / Reference
|
+-- Commit
|
+-- Tree
|
+-- Blob / Tree

---

## 2. Object Identity

MiniGit uses SHA-256 for object identity.

The resulting hexadecimal hash is the object identifier.

The canonical representation is:

- lowercase hexadecimal
- 64 hexadecimal characters
- no `0x` prefix

---

## 3. Blob Object

A Blob represents raw file content.

A Blob does not contain:

- filename
- directory path
- branch
- commit
- repository metadata

Blob identity is based on file content:

    blobHash = SHA256(fileContentBytes)

Therefore identical file bytes produce the same Blob hash.

Blob contents are treated as bytes.

MiniGit must not convert arbitrary file contents to a Java String before
hashing or storing them.

---

## 4. Tree Object

A Tree represents a directory snapshot.

A Tree contains entries referencing:

- Blob objects for files
- Tree objects for directories

A Tree entry contains:

- name
- objectHash
- objectType
- mode

Where:

- `name` is the file or directory name
- `objectHash` is the referenced Blob or Tree hash
- `objectType` is BLOB or TREE
- `mode` is the stored permission mode

Tree entries must be written in deterministic order.

The canonical ordering is lexicographical ordering of the entry name.

A Tree does not duplicate file contents.

---

## 5. Commit Object

A Commit represents a repository version.

A Commit points to a root Tree.

A Commit contains:

- root tree hash
- parent commit hash
- author
- timestamp
- message

An initial commit has zero parents.

A normal commit has one parent.

A merge commit may have multiple parents when merge support requires it.

Commit object identity is:

    commitHash = SHA256(serializedCommitBytes)

The serialized representation must be deterministic.

---

## 6. Object Types

The canonical MiniGit object types are:

- BLOB
- TREE
- COMMIT

No additional persistent object type should be introduced without
updating the object format specification.

---

## 7. Object Store

The object store must provide operations equivalent to:

    write(hash, data)
    read(hash)
    exists(hash)
    delete(hash)

The object store is filesystem-based.

The object store must not depend on:

- Spring MVC
- Spring Security
- JPA
- MySQL
- HTTP requests

---

## 8. Golden Fixtures

Persistent object implementations must eventually have golden fixtures.

A golden fixture contains:

- object type
- input data
- serialized bytes
- expected SHA-256

Golden fixtures prevent accidental changes to the persistent object format.

---

## 9. Compatibility Rule

The object format is persistent.

Changing:

- field order
- separators
- encoding
- entry ordering
- object identity rules
- commit serialization
- tree serialization

is a MiniGit format change.

Such a change requires:

1. updating this document;
2. updating golden fixtures;
3. updating object tests;
4. reviewing compatibility with existing repositories.

No developer should silently change the object format during
implementation.