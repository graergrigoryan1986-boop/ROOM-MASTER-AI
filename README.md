# ROOM MASTER AI

Android application for room photo analysis and interior redesign.

## Product requirements
- Supports living rooms, bedrooms, kitchens, bathrooms, children's rooms, hallways, offices and other spaces.
- Preserve all existing furniture as a hard design requirement.
- Prepare two alternative design concepts.
- Hybrid workflow: photo intake and project storage on-device; AI visualization online.

## Implemented in stage 1
- Android photo picker.
- Room type selection.
- Private local photo and project storage.
- Android debug APK build through GitHub Actions.

## Implemented in stage 2
- Separate persistent project folders; multiple projects are retained.
- Project metadata model (room, style, palette, notes, image dimensions, furniture-preservation requirement and two alternatives).
- On-device image metadata analysis (pixel dimensions, megapixels and aspect ratio) without uploading the photo.
- Design brief controls for style, color direction and additional requirements.
- Saved-project list and reopening of saved room photos and settings.
- Furniture preservation is stored as a required constraint, not represented as an already-verified AI result.

## Build
The workflow at `.github/workflows/android.yml` builds a debug APK on pushes to the default branch and uploads it as an Actions artifact.

## Not yet connected
Real AI image-to-image generation, furniture segmentation/masks, room geometry measurement, cloud upload, and final export are not yet integrated. Reliable furniture preservation requires detecting and protecting furniture, doors and windows with masks and validating the generated result. A secure cloud backend and an AI visualization provider/API credential will be needed; no secret API key is stored in this repository.
