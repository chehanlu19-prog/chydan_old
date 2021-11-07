import store from './store'
import Vue from 'vue'
import App from './App'


Vue.config.productionTip = false










App.mpType = 'app'
//统一提示方便全局修改
const msg = (title, icon = 'none', duration = 2000, mask = false) => {
	if (Boolean(title) === false) {
		return;
	}
	uni.showToast({
		title,
		duration,
		mask,
		icon
	});
}
const storageKey = 'userStorage'
const cashierStorageKey = 'cashierStorage'
const request = function() {
	const request = {};
	request.bizSysId = uni.getStorageSync(storageKey).bizSysId;
	request.userId = uni.getStorageSync(storageKey).userId;
	request.deviceType = uni.getStorageInfoSync(storageKey).deviceType;
	return request;
}

const post = async function(url, data) {
	let request = this.$api.cashierRequest()
	request.bizContent = data
	let [error, resp] = await uni.request({
		url:  url,
		method: 'POST',
		header: {
			'content-type': 'application/json',
			'access-token': this.$cache.getCashierKey('access-token')
		},
		data: request
	})
	let respCode = resp.data.code;
	if (respCode != '10000') {
		this.$api.msg(resp.data.msg)
	}
	return resp.data.bizContent
}

Vue.prototype.$cashierPost = post

const cashierRequest = function() {
	const request = {};
	request.bizSysId = uni.getStorageSync(cashierStorageKey).bizSysId;
	request.userId = uni.getStorageSync(cashierStorageKey).userId;
	request.deviceType = uni.getStorageSync(cashierStorageKey).deviceType;
	return request;
}

const deviceType = function() {
	let deviceType = ''
	uni.getSystemInfo({
		success: function(result) {
			if (!result) {
				return
			}
			if (result.platform == 'ios') {
				deviceType = 'IOS'
			} else if (result.platform == 'android') {
				deviceType = 'Android'
			} else {
				deviceType = 'PC'
			}
		}
	})
	return deviceType
}

//定义访问后端url前缀全局变量
Vue.prototype.$url = '/';
// Vue.prototype.$validate = validate



const setKey = function(key, value) {
	let userStorage = uni.getStorageSync(storageKey);
	if (!userStorage) {
		userStorage = {}
	}
	userStorage[key] = value;
	uni.setStorageSync(storageKey, userStorage)
}

const getKey = function(key) {
	let userStorage = uni.getStorageSync(storageKey);
	if (!userStorage) {
		userStorage = {}
	}
	return userStorage[key]
}

const remove = function(key) {
	let userStorage = uni.getStorageSync(storageKey);
	if (!userStorage) {
		userStorage = {}
	}
	delete userStorage[key]
	uni.setStorageSync(storageKey, userStorage)
}

const clear = function() {
	uni.removeStorageSync(storageKey);
}

const setCashierKey = function(key, value) {
	let userStorage = uni.getStorageSync(cashierStorageKey);
	if (!userStorage) {
		userStorage = {}
	}
	userStorage[key] = value;
	uni.setStorageSync(cashierStorageKey, userStorage)
}

const getCashierKey = function(key) {
	let userStorage = uni.getStorageSync(cashierStorageKey);
	if (!userStorage) {
		userStorage = {}
	}
	return userStorage[key]
}

const removeKey = function(key) {
	let userStorage = uni.getStorageSync(cashierStorageKey);
	if (!userStorage) {
		userStorage = {}
	}
	delete userStorage[key]
	uni.setStorageSync(cashierStorageKey, userStorage)
}

const clearKey = function() {
	uni.removeStorageSync(cashierStorageKey);
}

Vue.prototype.$cache = {
	setKey,
	getKey,
	remove,
	clear,
	setCashierKey,
	getCashierKey,
	removeKey,
	clearKey
};

const app = new Vue({
	...App
})
app.$mount()
