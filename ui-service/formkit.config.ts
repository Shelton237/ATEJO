import {defineFormKitConfig} from "@formkit/vue";
import {generateClasses} from "@formkit/themes";
import {fr} from '@formkit/i18n';

const globalInputClass = 'input input-bordered w-full h-11 formkit-invalid:outline-red-600' +
    ' formkit-invalid:border-2 formkit-invalid:focus:border formkit-invalid:border-red-600';

export default defineFormKitConfig({
    config: {
        classes: generateClasses({
            'text, email, password, select': {
                input: 'input input-bordered w-full h-11 formkit-invalid:outline-red-600' +
                    ' formkit-invalid:border-2 formkit-invalid:focus:border formkit-invalid:border-red-600',
            },
            global: {
                form: 'w-full',
                outer: 'mb-3 w-full',
                inner: 'relative',
                label: 'font-semibold',
                message: 'text-sm text-red-600 font-medium',
                icon: 'absolute top-1/2 -translate-y-1/2',
                prefixIcon: 'p-1 left-1.5 bg-zinc-200 rounded formkit-invalid:text-red-500',
                suffixIcon: 'p-1.5 right-2 hover:bg-zinc-200 rounded-full transition',
                selectIcon: 'w-5 h-5 pointer-events-none absolute right-4',
            },
            text: {input: globalInputClass},
            email: {input: globalInputClass},
            password: {input: globalInputClass},
            select: {input: globalInputClass},
            date: {input: globalInputClass},
            radio: {input: 'radio radio-primary'}
        })
    },
    locales: {fr},
    locale: 'fr',
    icons: {
        user: '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="none"><path stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M13 14h-2a7 7 0 0 0-7 7h16a7 7 0 0 0-7-7Z"/><circle cx="12" cy="7" r="4" stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"/></svg>',
        password: '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="none"><path' +
            ' stroke="currentColor" stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12' +
            ' 16.5v-2M16.5 9V6.5a4.5 4.5 0 1 0-9 0V9"/><path stroke="currentColor" stroke-linecap="round"' +
            ' stroke-width="1.5" d="M18 9H6a2 2 0 0 0-2 2l.001 9a2 2 0 0 0 2 2H18a2 2 0 0 0 2-2v-9a2 2 0 0' +
            ' 0-2-2Z"/></svg>',
        eye: '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="none"><path stroke="currentColor"' +
            ' stroke-width="1.5" d="M15 12a3 3 0 1 0-6 0 3 3 0 0 0 6 0Z"/><path stroke="currentColor" stroke-linejoin="round" stroke-width="1.5" d="M12 5c4.182 0 7.764 4.013 9.257 5.962.474.62.474 1.457 0 2.076C19.764 14.987 16.182 19 12 19c-4.182 0-7.764-4.013-9.257-5.962a1.692 1.692 0 0 1 0-2.076C4.236 9.013 7.818 5 12 5Z"/></svg>',
        eyeClosed: '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="none"><path' +
            ' stroke="currentColor" stroke-linecap="square" stroke-width="1.5" d="M19.439 15.439C21 14 22 12 22 12c-1.5-3-5.31-7-10-7-.908 0-1.77.155-2.582.418m7.582 12C15.566 18.338 13.88 19 12 19c-4.69 0-8.5-4-10-7 0 0 1.5-3 4.5-5.082"/><path stroke="currentColor" stroke-linecap="square" stroke-width="1.5" d="M9.858 10A2.929 2.929 0 1 0 14 14.142M3 3l18 18"/></svg>',
        search: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="none"><path d="M17.5 17.5 22 22" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/><path d="M20 11a9 9 0 1 0-18 0 9 9 0 0 0 18 0Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/></svg>`,
        'arrow-down': `<svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><path d="M18.593 8.195a1 1 0 0 1 .212 1.398 53.178 53.178 0 0 1-2.457 3.063c-.662.762-1.396 1.55-2.081 2.156-.342.302-.695.58-1.04.787-.316.19-.751.401-1.227.401-.476 0-.912-.21-1.228-.401a7.383 7.383 0 0 1-1.039-.787c-.685-.606-1.42-1.394-2.081-2.156a53.24 53.24 0 0 1-2.457-3.063A1 1 0 0 1 6 8h12c.206 0 .414.063.593.195Z" fill="currentColor"/></svg>`,
    }
});