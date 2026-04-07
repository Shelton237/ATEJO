import {useAuthStore} from "~/stores/auth.store";

export default defineNuxtRouteMiddleware(to => {
    const {token} = storeToRefs(useAuthStore());
    if (!token.value && to.fullPath.includes('dashboard')) {
        return navigateTo('/auth/login');
    }
});