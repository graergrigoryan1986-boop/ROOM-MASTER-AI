# ROOM MASTER AI

Android application for room analysis and interior redesign.

## Confirmed product requirements
- Android application.
- All room types.
- Preserve all existing furniture as a primary design constraint.
- Produce two alternative design concepts.
- Hybrid workflow: photo selection, project storage and preliminary work on-device; AI visualization online.

## Current MVP
- Import a room photo using Android's system photo picker.
- Select a room type.
- Save the photo and project metadata in the app's private storage.
- Display the two requested alternative-result slots and clearly explain the current visualization integration status.

## Build
The GitHub Actions workflow at `.github/workflows/android.yml` builds a debug APK on pushes to the default branch and uploads it as an Actions artifact.

## Important status
This is an initial Android MVP, not the finished AI interior-design product. Actual AI image generation, furniture-preservation validation, measurement/room analysis, and export are not yet integrated. These require an online visualization provider and additional implementation.
