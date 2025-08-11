// import { createRouter, createWebHistory } from 'vue-router'
// import LoginComponent from '../components/LoginComponent.vue'
// import TechnicianComponent from '../components/TechnicianComponent.vue'
// import ProjectComponent from '../components/ProjectComponent.vue'
// import PhotoRecordComponent from '../components/PhotoRecordComponent.vue'
//
// const routes = [
//     {
//         path: '/',
//         name: 'Login',
//         component: LoginComponent
//     },
//     {
//         path: '/admin',
//         name: 'Admin',
//         component: AdminComponent,
//         meta: {
//             requiresAuth: true,
//             role: 'ADMIN'
//         }
//     },
//     {
//         path: '/technician',
//         name: 'Technician',
//         component: TechnicianComponent,
//         meta: {
//             requiresAuth: true,
//             role: 'TECHNICIAN'
//         }
//     },
//     {
//         path: '/projects',
//         name: 'Projects',
//         component: ProjectComponent,
//         meta: {
//             requiresAuth: true,
//             role: 'ADMIN'
//         }
//     },
//     {
//         path: '/technician/project/:projectId/record-photo',
//         name: 'photoRecord',
//         component: PhotoRecordComponent,
//         props: true,
//         meta: {
//             requiresAuth: true,
//             role: 'TECHNICIAN'
//         }
//     }
// ]
//
// const router = createRouter({
//     history: createWebHistory(),
//     routes
// })
//
// // Lógica para la autenticación
// router.beforeEach((to, from, next) => {
//     const publicPages = ['/'];
//     const authRequired = !publicPages.includes(to.path);
//     const loggedIn = localStorage.getItem('user');
//
//     if (authRequired && !loggedIn) {
//         return next('/');
//     }
//
//     const user = loggedIn ? JSON.parse(loggedIn) : null;
//     if (to.meta.role && user && to.meta.role !== user.role) {
//         alert('Acceso denegado. No tienes permisos para ver esta página.');
//         return next('/technician');
//     }
//
//     next();
// });
//
// export default router