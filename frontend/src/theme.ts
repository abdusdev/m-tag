import { createTheme } from "@mantine/core";

// The single place for colors, type and shapes used by every page.
// The green is motorway signage; Overpass is drawn from road-sign lettering.
export const theme = createTheme({
  primaryColor: "motorway",
  primaryShade: 8,
  colors: {
    motorway: [
      "#eaf6f1",
      "#d6eae2",
      "#a9d4c2",
      "#79bd9f",
      "#53aa83",
      "#3a9e71",
      "#2b9867",
      "#1b8356",
      "#0b6b4f",
      "#005a40",
    ],
  },
  fontFamily: "'Overpass Variable', system-ui, sans-serif",
  headings: { fontFamily: "'Overpass Variable', system-ui, sans-serif", fontWeight: "800" },
  defaultRadius: "md",
  cursorType: "pointer",
  // Plain objects, so the server-side layout can import this file
  components: {
    Card: { defaultProps: { withBorder: true, radius: "lg", padding: "lg" } },
    Button: { defaultProps: { fw: 700 } },
    Badge: { defaultProps: { variant: "light", tt: "none", size: "lg" } },
  },
});
