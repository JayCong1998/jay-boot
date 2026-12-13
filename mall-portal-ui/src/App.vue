<script setup lang="ts">
import { computed, ref } from 'vue'
import { ArrowRightOutlined, DownOutlined, SafetyCertificateOutlined, SearchOutlined, InboxOutlined, QuestionCircleOutlined } from '@ant-design/icons-vue'
import eclipse from './assets/collectibles/eclipse.webp'
import floatingIsland from './assets/collectibles/floating-island.webp'
import redTide from './assets/collectibles/red-tide.webp'
import beyondGravity from './assets/collectibles/beyond-gravity.webp'

const categories = ['全部藏品', '数字艺术', '3D 雕塑', '文博文创']
const activeCategory = ref('全部藏品')
const query = ref('')
const sort = ref('latest')

const collectibles = [
  { title: '浮屿化石', series: '地貌档案', category: '3D 雕塑', status: '发售中', edition: '800', price: 39, image: floatingIsland, description: '一枚由玻璃质感与化石纹理构成的浮屿标本。' },
  { title: '赤潮回声', series: '远古回声', category: '数字艺术', status: '即将发售', edition: '600', price: 49, image: redTide, description: '以菊石螺旋为原型，定格层层叠叠的远古纹路。' },
  { title: '引力之外', series: '星轨志', category: '3D 雕塑', status: '发售中', edition: '1,200', price: 59, image: beyondGravity, description: '沿着淡紫色行星的环带，捕捉静止的轨道。' },
]

const services = [
  { icon: InboxOutlined, title: '进入我的藏馆', detail: '查看已收藏的作品', content: '暂无已收藏的作品。' },
  { icon: SafetyCertificateOutlined, title: '查看发行规则', detail: '了解发售和购买规则', content: '每件藏品的发行状态和限量份数以藏品卡片所示为准。' },
  { icon: QuestionCircleOutlined, title: '获取购买帮助', detail: '查询订单与常见问题', content: '当前为商城展示页面，可以浏览藏品和查看发行信息。' },
]

const results = computed(() => {
  const term = query.value.trim().toLowerCase()
  const matches = collectibles.filter(item =>
    (activeCategory.value === categories[0] || activeCategory.value === item.category) &&
    [item.title, item.series, item.category].some(value => value.toLowerCase().includes(term)),
  )
  if (sort.value === 'price-asc') return matches.sort((a, b) => a.price - b.price)
  if (sort.value === 'price-desc') return matches.sort((a, b) => b.price - a.price)
  return matches
})

const market = ref<HTMLElement | null>(null)
const modal = ref<HTMLDialogElement | null>(null)
const panel = ref({ title: '', detail: '' })
function showPanel(title: string, detail: string) {
  panel.value = { title, detail }
  modal.value?.showModal()
}

function resetMarket() {
  query.value = ''
  activeCategory.value = '全部藏品'
  sort.value = 'latest'
}
</script>

<template>
  <header id="top" class="site-header">
    <div class="shell header-row">
      <a class="brand" href="#top" aria-label="JayBoot 数字藏品首页">
        <span class="brand-mark"><svg viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="m12 3 8.5 5v8L12 21l-8.5-5V8L12 3Zm0 5 4 4-4 4-4-4 4-4Z" /></svg></span>
        <strong>JayBoot</strong>
        <span class="brand-category">数字藏品</span>
      </a>

      <nav class="site-nav" aria-label="主导航">
        <a href="#top" class="current" aria-current="page">首页</a>
        <a href="#market">藏品市场</a>
        <button type="button" @click="showPanel('我的藏馆', services[0]!.content)">我的藏馆</button>
        <button type="button" @click="showPanel('帮助中心', services[2]!.content)">帮助中心</button>
      </nav>

      <div class="header-actions">
        <form class="search" role="search" @submit.prevent="market?.scrollIntoView()">
          <button type="submit" aria-label="搜索"><SearchOutlined aria-hidden="true" /></button>
          <input v-model="query" type="search" placeholder="搜索藏品或系列" aria-label="搜索藏品或系列" />
        </form>
        <button type="button" class="login" @click="showPanel('登录 / 注册', '当前为商城展示页面。')">登录 / 注册</button>
      </div>
    </div>
  </header>

  <main>
    <section class="hero" aria-labelledby="hero-title">
      <img class="hero-image" :src="eclipse" alt="" width="1440" height="520" fetchpriority="high" />
      <div class="shell hero-inner">
        <p class="release-label">限量首发</p>
        <h1 id="hero-title">日蚀标本</h1>
        <p class="hero-english">ECLIPSE SPECIMEN</p>
        <p class="hero-description">以黑曜石与琥珀光为灵感，收藏一次日蚀。</p>
        <button type="button" class="hero-button" @click="showPanel('日蚀标本', '系列编号 NO. 001 · 发行总量 500 份')">
          查看藏品 <ArrowRightOutlined aria-hidden="true" />
        </button>
        <dl class="hero-meta">
          <div><dt>系列编号</dt><dd>NO. 001</dd></div>
          <div><dt>发行总量</dt><dd>500 份</dd></div>
        </dl>
      </div>
    </section>

    <section id="market" ref="market" class="shell market" aria-labelledby="market-title">
      <div class="market-heading">
        <h2 id="market-title">藏品市场</h2>
        <button type="button" class="see-all" @click="resetMarket">查看全部 <ArrowRightOutlined aria-hidden="true" /></button>
      </div>

      <div class="market-controls">
        <div class="categories" aria-label="藏品分类">
          <button v-for="category in categories" :key="category" type="button" :aria-pressed="activeCategory === category" @click="activeCategory = category">
            {{ category }}
          </button>
        </div>
        <label class="sort">
          <select v-model="sort" aria-label="藏品排序">
            <option value="latest">最新发布</option>
            <option value="price-asc">价格从低到高</option>
            <option value="price-desc">价格从高到低</option>
          </select>
          <DownOutlined aria-hidden="true" />
        </label>
      </div>

      <div v-if="results.length" class="cards">
        <article v-for="item in results" :key="item.title" class="card">
          <img :src="item.image" alt="" width="404" height="228" />
          <div class="card-body">
            <p class="card-meta">{{ item.series }} <span>/</span> {{ item.category }}</p>
            <div class="card-heading">
              <h3><button type="button" @click="showPanel(item.title, item.description)">{{ item.title }}</button></h3>
              <span class="status" :class="{ upcoming: item.status === '即将发售' }">{{ item.status }}</span>
            </div>
            <div class="card-bottom">
              <strong>¥ {{ item.price.toFixed(2) }}</strong>
              <span>限量 {{ item.edition }} 份</span>
            </div>
          </div>
        </article>
      </div>
      <p v-else class="empty" role="status">未找到匹配的藏品</p>
    </section>

    <section class="service-band" aria-label="服务入口">
      <div class="shell services">
        <button v-for="service in services" :key="service.title" type="button" @click="showPanel(service.title, service.content)">
          <component :is="service.icon" aria-hidden="true" />
          <span><strong>{{ service.title }}</strong><small>{{ service.detail }}</small></span>
        </button>
      </div>
    </section>
  </main>

  <footer class="site-footer">
    <div class="shell footer-row">
      <a class="brand" href="#top" aria-label="返回 JayBoot 首页">
        <svg class="footer-mark" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="m12 3 8.5 5v8L12 21l-8.5-5V8L12 3Zm0 5 4 4-4 4-4-4 4-4Z" /></svg>
        <strong>JayBoot</strong>
      </a>
      <span class="copyright">© 2026 JayBoot</span>
      <nav aria-label="页脚导航">
        <button type="button" @click="showPanel('用户协议', '当前为商城展示页面。')">用户协议</button>
        <button type="button" @click="showPanel('隐私政策', '当前展示页面仅在本地筛选藏品。')">隐私政策</button>
        <button type="button" @click="showPanel('帮助中心', services[2]!.content)">帮助中心</button>
      </nav>
    </div>
  </footer>

  <dialog ref="modal" class="detail-panel" aria-labelledby="panel-title">
    <h2 id="panel-title">{{ panel.title }}</h2>
    <p>{{ panel.detail }}</p>
    <form method="dialog"><button>关闭</button></form>
  </dialog>
</template>
