<script>
import store from './store/index';
import navigationGuard from './utils/navigationGuard';

export default {
	onLaunch: function() {
		console.log('App Launch');
		// 初始化store
		store.init();
		// 设置导航守卫
		navigationGuard.setupNavigationGuard();
	},
	onShow: function() {
		console.log('App Show');
		// 暴露store到全局对象，方便在页面中使用
		this.$store = store;
	},
	onHide: function() {
		console.log('App Hide')
	}
}
</script>

<style>
	/*每个页面公共css */
</style>
