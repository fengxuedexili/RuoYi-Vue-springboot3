<script setup>
import { RouterLink, RouterView } from 'vue-router'


import Head1 from './components/head.vue'
import Foot1 from './components/foot.vue'
</script>

<template>
    <div>
        <Head1/>
        <RouterView />
        <Foot1 />
    </div>  

</template>

