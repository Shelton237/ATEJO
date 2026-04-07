import type {Config} from 'tailwindcss'
import colors from "tailwindcss/colors";

export default {
    content: [
        "./components/**/*.{js,vue,ts}",
        "./layouts/**/*.vue",
        "./pages/**/*.vue",
        "./plugins/**/*.{js,ts}",
        "./app.vue",
        "./error.vue",
        "./formkit.config.ts",
        "./formkit.theme.ts"
    ],

    theme: {
        extend: {},
        backgroundImage: {
            shape: "url('/assets/images/shape.png')",
            'logo-2': "url('/assets/images/logo-2.svg')",
        },
        fontFamily: {
            genesize: ['Genesize Grotesk', 'sans-serif']
        },
        colors: {
            currentColor: colors.current,
            transparent: colors.transparent,
            white: colors.white,
            black: colors.black,
            zinc: colors.zinc,
            red: colors.red,
            yellow: '#FFF6A4',
            main: '#00A500',
            t: '#192825',
            default: '#4D6079',
            gray: {
                default: '#EDF0F5',
                light: '#F7F8F8',
                dark: '#E4E7EB',
            },
            'deep-blue': '#0D2C41',
        },
    },

    plugins: [require('daisyui'), require('@formkit/themes/tailwindcss')],

    daisyui: {
        themes: [
            {
                'atejo-theme': {
                    primary: '#00A500',
                    error: colors.red["600"],
                    "--rounded-box": "0.5rem",
                    "--rounded-btn": "0.35rem",
                }
            }
        ],
    },

} satisfies Config

