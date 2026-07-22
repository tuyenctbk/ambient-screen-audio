# Localization Strategy

AetherScreen aims to support 15+ high-impact languages to reach a global audience across Mobile, TV, and Wear OS.

## Current Support (15)

- [x] English (en) - Default
- [x] Spanish (es)
- [x] French (fr)
- [x] Vietnamese (vi)
- [x] Chinese (zh-CN)
- [x] German (de)
- [x] Portuguese (pt)
- [x] Japanese (ja)
- [x] Korean (ko)
- [x] Russian (ru)
- [x] Italian (it)
- [x] Hindi (hi)
- [x] Arabic (ar) - RTL Supported
- [x] Turkish (tr)
- [x] Indonesian (id)

## Implementation Workflow

1. **Extraction**: Ensure all strings are in `values/strings.xml` (no hardcoded strings).
2. **Translation**: Use AI or professional services for translation.
3. **Verification**: Verify layout on TV and Wear OS (smaller screens/constrained space).
4. **RTL Support**: Test UI mirroring for Arabic and other RTL languages.
