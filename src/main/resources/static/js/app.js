const { createApp, ref, onMounted } = Vue;

createApp({
    setup() {
        const goods = ref(null);

        onMounted(async () => {
            // 从URL获取商品ID (例如: /index.html?id=1)
            const urlParams = new URLSearchParams(window.location.search);
            const goodsId = urlParams.get('id') || 1; // 默认为1

            try {
                const response = await fetch(`/api/goods/${goodsId}`);
                if (response.ok) {
                    goods.value = await response.json();
                } else {
                    console.error('获取商品信息失败');
                }
            } catch (error) {
                console.error('请求错误:', error);
            }
        });

        return {
            goods
        };
    }
}).mount('#app');
