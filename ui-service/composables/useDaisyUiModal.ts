export const useDaisyUiModal = (isOpen: boolean = false) => {
    const isModalOpen = ref<boolean>(isOpen);
    const modalRef = ref<HTMLElement>();

    const closeModal = () => {
        //@ts-ignore
        modalRef.value?.close()
        isModalOpen.value = false
    }

    const openModal = () => {
        //@ts-ignore
        modalRef.value?.showModal()
        isModalOpen.value = true
    }

    onMounted(() => {
        if (isModalOpen.value) {
            openModal();
        }
        closeModal();
    });

    return {
        isModalOpen,
        modalRef,
        closeModal,
        openModal
    }
}