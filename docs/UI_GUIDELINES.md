# UI guidelines

A Samsung One UI style shell with Google Play Store style app pages.

## Principles

1. No empty bands: headers put their title where the eye starts.
2. Content sits on rounded cards over a soft grey page.
3. Long text opens on its own screen.
4. Keep edges and gaps consistent: 16 dp at the sides, 10–12 dp between cards.

## Colour (`app/theme/Color.kt`)

| Role | Light | Dark |
|---|---|---|
| Primary | `#2563EB` | `#60A5FA` |
| Page | `#F3F4F6` | `#0B0F14` |
| Card | `#FFFFFF` | `#151C28` |
| Text | `#111827` | `#E5E7EB` |
| Secondary text | `#6B7280` | `#9CA3AF` |

## Shape and type

The typeface is Plus Jakarta Sans (`app/theme/Type.kt`). Featured cards and app page headers take a
colour from the app icon (`rememberAccent`), darkened until white text reads on it.

Cards use a 24 dp radius; buttons, chips and the search field are pills. Headings are bold.

## Icons

[Lucide](https://lucide.dev), listed in `ui/components/TagyardIcons.kt`. The selected tab uses a filled
variant (`res/drawable/ic_tab_*_filled.xml`).

## App icon

A release tag with a download arrow over a second tag. Sources are in `branding/`.
