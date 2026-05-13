# surf-configurate

A patch-based fork of [SpongePowered/Configurate](https://github.com/SpongePowered/Configurate).  
Changes are maintained as a series of Git patches on top of the upstream release, making it easy to
track upstream updates and keep the diff minimal and reviewable.

## Project Structure

| Path                | Description                                                     |
|---------------------|-----------------------------------------------------------------|
| `Configurate/`      | The patched working copy (git worktree, do not commit directly) |
| `patches/`          | Ordered `.patch` files that are applied on top of upstream      |
| `scripts/`          | Shell scripts used by the Gradle tasks                          |
| `gradle.properties` | Upstream repository URL and pinned ref (`upstreamRef`)          |

## Getting Started

```bash
# 1. Clone & pin the upstream repository (run once, or after a version bump)
./gradlew initUpstream

# 2. Apply all patches → Configurate/ now contains the forked state
./gradlew applyPatches
```

## Development Workflow

```bash
# Make changes inside the patched working copy
cd Configurate
# ... edit files ...
git add .
git commit -m "feat: my change"

# Write commits back to patches/
cd ..
./gradlew rebuildPatches

# Commit the updated patches to the repository
git add patches/
git commit -m "rebuild patches"
```

## Updating Upstream

1. Set the new version tag in `gradle.properties`:
   ```properties
   upstreamRef=4.3.0
   ```
2. Re-initialise and re-apply:
   ```bash
   ./gradlew initUpstream applyPatches
   ```
3. Resolve any conflicts inside `Configurate/` using standard `git am` commands:
   ```bash
   # inside Configurate/
   # fix conflict, then:
   git add .
   git am --continue
   ```
4. Rebuild the patches once all conflicts are resolved:
   ```bash
   ./gradlew rebuildPatches
   ```

## Gradle Tasks

| Task             | Description                                                               |
|------------------|---------------------------------------------------------------------------|
| `initUpstream`   | Clones or fetches the upstream repository and checks out `upstreamRef`    |
| `applyPatches`   | Resets `Configurate/` to upstream and applies all patches from `patches/` |
| `rebuildPatches` | Exports commits in `Configurate/` since `upstream` as patch files         |
