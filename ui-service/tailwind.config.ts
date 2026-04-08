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
            sans: ['Inter', 'Roboto', 'sans-serif'],
            genesize: ['Genesize Grotesk', 'sans-serif']
        },
        colors: {
            currentColor: colors.current,
            transparent: colors.transparent,
            white: colors.white,
            black: colors.black,
            zinc: colors.zinc,
            slate: colors.slate,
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
            'deep-blue': '#1a2d4a',
        },
    },

    plugins: [require('daisyui'), require('@formkit/themes/tailwindcss')],

    daisyui: {
        themes: [
            {
                'atejo-theme': {
                    primary: '#1a2d4a',
                    success: '#00A500',
                    error: colors.red["600"],
                    "--rounded-box": "1rem",
                    "--rounded-btn": "0.75rem",
                }
            }
        ],
    },

} satisfies Config

