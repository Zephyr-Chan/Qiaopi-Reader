// ===== 移动端菜单切换 =====
document.getElementById('menu-toggle').addEventListener('click', function() {
    var mobileMenu = document.getElementById('mobile-menu');
    mobileMenu.classList.toggle('hidden');
});

// ===== 导航栏滚动效果 =====
window.addEventListener('scroll', function() {
    var header = document.querySelector('header');
    if (window.scrollY > 50) {
        header.classList.add('py-2');
        header.classList.remove('py-4');
    } else {
        header.classList.add('py-4');
        header.classList.remove('py-2');
    }
});

// ===== 平滑滚动 =====
document.querySelectorAll('a[href^="#"]').forEach(function(anchor) {
    anchor.addEventListener('click', function (e) {
        e.preventDefault();

        var targetId = this.getAttribute('href');
        var targetElement = document.querySelector(targetId);

        if (targetElement) {
            window.scrollTo({
                top: targetElement.offsetTop - 80,
                behavior: 'smooth'
            });

            // 关闭移动端菜单
            document.getElementById('mobile-menu').classList.add('hidden');
        }
    });
});

// ===== 图表初始化 =====
// 时间分布图表
var timeCtx = document.getElementById('timeChart').getContext('2d');
new Chart(timeCtx, {
    type: 'bar',
    data: {
        labels: ['1850-1899', '1900-1911', '1912-1949', '1950-1978', '1979-2000'],
        datasets: [{
            label: '侨批数量',
            data: [1200, 2800, 5600, 1800, 1100],
            backgroundColor: 'rgba(30, 58, 138, 0.7)',
            borderColor: 'rgba(30, 58, 138, 1)',
            borderWidth: 1
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
            y: {
                beginAtZero: true
            }
        }
    }
});

// 地区分布图表
var regionCtx = document.getElementById('regionChart').getContext('2d');
new Chart(regionCtx, {
    type: 'pie',
    data: {
        labels: ['福建', '广东', '海南', '广西', '其他'],
        datasets: [{
            data: [45, 35, 10, 5, 5],
            backgroundColor: [
                'rgba(30, 58, 138, 0.8)',
                'rgba(212, 175, 55, 0.8)',
                'rgba(72, 187, 120, 0.8)',
                'rgba(237, 100, 166, 0.8)',
                'rgba(160, 174, 192, 0.8)'
            ],
            borderColor: [
                'rgba(30, 58, 138, 1)',
                'rgba(212, 175, 55, 1)',
                'rgba(72, 187, 120, 1)',
                'rgba(237, 100, 166, 1)',
                'rgba(160, 174, 192, 1)'
            ],
            borderWidth: 1
        }]
    },
    options: {
        responsive: true,
        maintainAspectRatio: false
    }
});

// ===== 收藏功能 =====
document.querySelectorAll('.fa-bookmark-o').forEach(function(icon) {
    icon.addEventListener('click', function(e) {
        e.preventDefault();
        e.stopPropagation();

        if (this.classList.contains('fa-bookmark-o')) {
            this.classList.remove('fa-bookmark-o');
            this.classList.add('fa-bookmark');
            this.parentElement.classList.add('text-accent');
            showNotification('已添加到收藏');
        } else {
            this.classList.remove('fa-bookmark');
            this.classList.add('fa-bookmark-o');
            this.parentElement.classList.remove('text-accent');
            showNotification('已从收藏中移除');
        }
    });
});

// ===== 侨批上传与OCR识别 =====
// API地址优先级：URL参数 > localStorage覆盖 > 本地局域网自动推导 > 线上默认地址
function normalizeApiBase(base) {
    var normalized = (base || '').replace(/\/$/, '');
    // 如果是纯域名地址，自动补齐后端 context-path，避免 404
    if (/^https?:\/\/[^\/]+$/.test(normalized)) {
        normalized += '/api';
    }
    return normalized;
}

var API_BASE = (function() {
    var searchParams = new URLSearchParams(window.location.search);
    var apiBaseFromQuery = searchParams.get('apiBase');
    if (apiBaseFromQuery) {
        localStorage.setItem('QIAOPI_API_BASE', apiBaseFromQuery);
        return normalizeApiBase(apiBaseFromQuery);
    }

    var apiBaseFromStorage = localStorage.getItem('QIAOPI_API_BASE');
    if (apiBaseFromStorage) {
        return normalizeApiBase(apiBaseFromStorage);
    }

    var hostname = location.hostname;
    var port = location.port;

    if (hostname === 'localhost' || hostname === '127.0.0.1') {
        return normalizeApiBase('http://localhost:8080/api');
    }

    // 常见本地静态服务端口（Live Server/Vite/React等）下，自动走同主机:8080
    var localFrontendPorts = ['3000', '4173', '5173', '5500', '8081'];
    if (localFrontendPorts.indexOf(port) !== -1) {
        return normalizeApiBase('http://' + hostname + ':8080/api');
    }

    return normalizeApiBase('https://api.qingma.de5.net');
})();

console.log('Qiaopi API_BASE:', API_BASE);

// 用于存储当前识别的简体文本，供翻译和分析使用
var currentConvertedText = '';
// 缓存分析结果，避免重复请求
var analysisCache = { translation: null, historicalAnalysis: null };

// 兼容后端返回的「整段 JSON 字符串」：前端自行切割字段展示
function tryParseAnalysisPayload(rawText) {
    if (!rawText || typeof rawText !== 'string') {
        return null;
    }

    var jsonStr = rawText.trim();
    if (jsonStr.indexOf('```json') === 0) {
        jsonStr = jsonStr.substring(7);
    } else if (jsonStr.indexOf('```') === 0) {
        jsonStr = jsonStr.substring(3);
    }
    if (jsonStr.lastIndexOf('```') === jsonStr.length - 3) {
        jsonStr = jsonStr.substring(0, jsonStr.length - 3);
    }

    jsonStr = jsonStr.trim();
    try {
        return JSON.parse(jsonStr);
    } catch (e) {
        return null;
    }
}

function buildTranslationDisplay(parsedPayload, fallbackText) {
    if (!parsedPayload) {
        return fallbackText || '（无翻译结果）';
    }

    var lines = [];
    lines.push('【现代中文翻译】');
    lines.push(parsedPayload.modern_translation || '（无翻译结果）');

    var explanations = parsedPayload.sentence_explanations;
    if (Array.isArray(explanations) && explanations.length > 0) {
        lines.push('');
        lines.push('【逐句解释】');
        explanations.forEach(function(item, idx) {
            lines.push((idx + 1) + '. ' + item);
        });
    }

    lines.push('');
    lines.push('【可能的真实意思】');
    lines.push(parsedPayload.real_meaning || '（无分析）');

    if (typeof parsedPayload.confidence !== 'undefined') {
        lines.push('');
        lines.push('【置信度】' + parsedPayload.confidence + ' / 100');
    }

    return lines.join('\n');
}

var fileInput = document.getElementById('file-input');
var uploadBtn = document.getElementById('upload-btn');
var previewImg = document.getElementById('preview-img');
var uploadPlaceholder = document.getElementById('upload-placeholder');
var resultPlaceholder = document.getElementById('result-placeholder');
var loadingSpinner = document.getElementById('loading-spinner');
var ocrResult = document.getElementById('ocr-result');
var originalTextEl = document.getElementById('original-text');
var convertedTextEl = document.getElementById('converted-text');
var errorMsgEl = document.getElementById('error-msg');
var errorTextEl = document.getElementById('error-text');

// 点击上传按钮 -> 触发文件选择
uploadBtn.addEventListener('click', function() {
    fileInput.click();
});

// 选择文件后 -> 预览图片 + 调用后端API
fileInput.addEventListener('change', function() {
    var file = this.files[0];
    if (!file) return;

    // 校验文件类型和大小
    if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
        showNotification('请上传 JPG 或 PNG 格式的图片');
        return;
    }
    if (file.size > 10 * 1024 * 1024) {
        showNotification('文件大小不能超过 10MB');
        return;
    }

    // 预览图片
    var reader = new FileReader();
    reader.onload = function(e) {
        previewImg.src = e.target.result;
        previewImg.classList.remove('hidden');
        uploadPlaceholder.classList.add('hidden');
    };
    reader.readAsDataURL(file);

    // 显示加载状态
    resultPlaceholder.classList.add('hidden');
    ocrResult.classList.add('hidden');
    errorMsgEl.classList.add('hidden');
    loadingSpinner.classList.remove('hidden');
    uploadBtn.disabled = true;
    uploadBtn.innerHTML = '<i class="fa fa-spinner fa-spin mr-2"></i>识别中...';

    // 发送到后端API
    var formData = new FormData();
    formData.append('file', file);

    fetch(API_BASE + '/ocr/upload', {
        method: 'POST',
        body: formData
    })
    .then(function(response) {
        return response.json();
    })
    .then(function(result) {
        loadingSpinner.classList.add('hidden');
        if (result.code === 200 && result.data) {
            originalTextEl.textContent = result.data.originalText || '（无识别结果）';
            convertedTextEl.textContent = result.data.convertedText || '（无转换结果）';
            ocrResult.classList.remove('hidden');
            showNotification('识别成功！');

            // 保存简体文本供后续分析使用
            currentConvertedText = result.data.convertedText || '';
            // 清除上次缓存
            analysisCache = { translation: null, historicalAnalysis: null };
            // 重置翻译和历史分析面板状态
            resetAnalysisPanels();
        } else {
            errorTextEl.textContent = result.message || '识别失败，请稍后重试';
            errorMsgEl.classList.remove('hidden');
        }
    })
    .catch(function(err) {
        loadingSpinner.classList.add('hidden');
        errorTextEl.textContent = '网络错误，请确认后端服务已启动（端口8080）';
        errorMsgEl.classList.remove('hidden');
        console.error('OCR请求失败:', err);
    })
    .finally(function() {
        uploadBtn.disabled = false;
        uploadBtn.innerHTML = '<i class="fa fa-upload mr-2"></i>上传新侨批';
        fileInput.value = '';
    });
});

// ===== Tab 切换功能 =====
document.querySelectorAll('.tab-btn').forEach(function(btn) {
    btn.addEventListener('click', function() {
        var targetPanel = this.getAttribute('data-tab');
        if (!targetPanel) return;

        // 切换按钮样式
        document.querySelectorAll('.tab-btn').forEach(function(b) {
            b.classList.remove('text-primary', 'font-medium', 'border-b-2', 'border-primary');
            b.classList.add('text-gray-500');
        });
        this.classList.remove('text-gray-500');
        this.classList.add('text-primary', 'font-medium', 'border-b-2', 'border-primary');

        // 切换面板
        document.querySelectorAll('.tab-panel').forEach(function(panel) {
            panel.classList.add('hidden');
        });
        var panel = document.getElementById(targetPanel);
        if (panel) {
            panel.classList.remove('hidden');
        }

        // 如果切换到翻译或历史分析，自动触发请求
        if (targetPanel === 'panel-translate' && !analysisCache.translation && currentConvertedText) {
            fetchAnalysis('translate');
        }
        if (targetPanel === 'panel-history' && !analysisCache.historicalAnalysis && currentConvertedText) {
            fetchAnalysis('history');
        }
    });
});

// ===== 调用 DeepSeek 分析接口 =====
function fetchAnalysis(type) {
    if (!currentConvertedText) {
        showNotification('请先上传侨批并完成识别');
        return;
    }

    var loadingEl, resultEl, errorEl, errorTextId, placeholderEl;

    if (type === 'translate') {
        loadingEl = document.getElementById('translate-loading');
        resultEl = document.getElementById('translate-result');
        errorEl = document.getElementById('translate-error');
        errorTextId = document.getElementById('translate-error-text');
        placeholderEl = document.getElementById('translate-placeholder');
    } else {
        loadingEl = document.getElementById('history-loading');
        resultEl = document.getElementById('history-result');
        errorEl = document.getElementById('history-error');
        errorTextId = document.getElementById('history-error-text');
        placeholderEl = document.getElementById('history-placeholder');
    }

    // 显示加载
    placeholderEl.classList.add('hidden');
    resultEl.classList.add('hidden');
    errorEl.classList.add('hidden');
    loadingEl.classList.remove('hidden');

    fetch(API_BASE + '/analysis/analyze', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text: currentConvertedText })
    })
    .then(function(response) {
        return response.json();
    })
    .then(function(result) {
        loadingEl.classList.add('hidden');
        if (result.code === 200 && result.data) {
            var parsedPayload = tryParseAnalysisPayload(result.data.translation);
            var displayTranslation = buildTranslationDisplay(parsedPayload, result.data.translation);
            var displayHistory = (parsedPayload && parsedPayload.historical_background)
                ? parsedPayload.historical_background
                : (result.data.historicalAnalysis || '（无分析结果）');

            // 缓存结果
            analysisCache.translation = displayTranslation;
            analysisCache.historicalAnalysis = displayHistory;

            if (type === 'translate') {
                resultEl.textContent = analysisCache.translation || '（无翻译结果）';
                resultEl.classList.remove('hidden');

                // 如果历史分析面板正在等结果，也更新
                var historyResult = document.getElementById('history-result');
                var historyLoading = document.getElementById('history-loading');
                var historyPlaceholder = document.getElementById('history-placeholder');
                if (analysisCache.historicalAnalysis) {
                    historyResult.textContent = analysisCache.historicalAnalysis;
                    historyResult.classList.remove('hidden');
                    historyLoading.classList.add('hidden');
                    historyPlaceholder.classList.add('hidden');
                }
            } else {
                resultEl.textContent = analysisCache.historicalAnalysis || '（无分析结果）';
                resultEl.classList.remove('hidden');

                // 同理更新翻译面板
                var translateResult = document.getElementById('translate-result');
                var translateLoading = document.getElementById('translate-loading');
                var translatePlaceholder = document.getElementById('translate-placeholder');
                if (analysisCache.translation) {
                    translateResult.textContent = analysisCache.translation;
                    translateResult.classList.remove('hidden');
                    translateLoading.classList.add('hidden');
                    translatePlaceholder.classList.add('hidden');
                }
            }
            showNotification(type === 'translate' ? '翻译完成！' : '历史分析完成！');
        } else {
            errorTextId.textContent = result.message || '分析失败，请稍后重试';
            errorEl.classList.remove('hidden');
        }
    })
    .catch(function(err) {
        loadingEl.classList.add('hidden');
        errorTextId.textContent = '网络错误，请确认后端服务已启动';
        errorEl.classList.remove('hidden');
        console.error('分析请求失败:', err);
    });
}

// ===== 重置翻译和历史分析面板 =====
function resetAnalysisPanels() {
    // 翻译面板
    document.getElementById('translate-placeholder').classList.remove('hidden');
    document.getElementById('translate-loading').classList.add('hidden');
    document.getElementById('translate-result').classList.add('hidden');
    document.getElementById('translate-error').classList.add('hidden');

    // 历史分析面板
    document.getElementById('history-placeholder').classList.remove('hidden');
    document.getElementById('history-loading').classList.add('hidden');
    document.getElementById('history-result').classList.add('hidden');
    document.getElementById('history-error').classList.add('hidden');
}

// ===== 侨批数据库按年代检索并弹窗展示图片 =====
var qiaopiYearRangeEl = document.getElementById('qiaopi-year-range');
var qiaopiSearchBtn = document.getElementById('qiaopi-search-btn');
var qiaopiModal = document.getElementById('qiaopi-modal');
var qiaopiModalClose = document.getElementById('qiaopi-modal-close');
var qiaopiModalYear = document.getElementById('qiaopi-modal-year');
var qiaopiModalLoading = document.getElementById('qiaopi-modal-loading');
var qiaopiModalEmpty = document.getElementById('qiaopi-modal-empty');
var qiaopiModalGrid = document.getElementById('qiaopi-modal-grid');

function encodeYearRangeKeyword(yearRange) {
    // 例如：1920-1929 -> 2029（取后两位拼接）
    var match = /^\d{2}(\d{2})-\d{2}(\d{2})$/.exec(yearRange || '');
    if (!match) {
        return '';
    }
    return match[1] + match[2];
}

function openQiaopiModal(yearText) {
    qiaopiModalYear.textContent = yearText || '-';
    qiaopiModal.classList.remove('hidden');
}

function closeQiaopiModal() {
    qiaopiModal.classList.add('hidden');
}

function setQiaopiModalState(state) {
    qiaopiModalLoading.classList.add('hidden');
    qiaopiModalEmpty.classList.add('hidden');
    qiaopiModalGrid.classList.add('hidden');
    if (state === 'loading') {
        qiaopiModalLoading.classList.remove('hidden');
    } else if (state === 'empty') {
        qiaopiModalEmpty.classList.remove('hidden');
    } else if (state === 'list') {
        qiaopiModalGrid.classList.remove('hidden');
    }
}

function buildImageSrc(raw) {
    if (!raw) {
        return '';
    }
    if (/^(https?:)?\/\//.test(raw) || raw.indexOf('data:image') === 0) {
        return raw;
    }
    if (raw.charAt(0) === '/') {
        return API_BASE + raw;
    }
    return API_BASE + '/' + raw;
}

function renderQiaopiImages(images) {
    qiaopiModalGrid.innerHTML = '';

    images.forEach(function(item, idx) {
        var src = buildImageSrc(item);
        var card = document.createElement('div');
        card.className = 'rounded-lg border border-gray-200 bg-gray-50 overflow-hidden';

        var img = document.createElement('img');
        img.src = src;
        img.alt = '侨批图片 ' + (idx + 1);
        img.className = 'w-full h-52 object-contain bg-white cursor-zoom-in';
        img.loading = 'lazy';
        img.addEventListener('click', function() {
            window.open(src, '_blank');
        });

        var footer = document.createElement('div');
        footer.className = 'px-3 py-2 text-xs text-gray-500 truncate';
        footer.textContent = item;

        card.appendChild(img);
        card.appendChild(footer);
        qiaopiModalGrid.appendChild(card);
    });
}

if (qiaopiSearchBtn && qiaopiYearRangeEl) {
    qiaopiSearchBtn.addEventListener('click', function() {
        var yearRange = qiaopiYearRangeEl.value;
        if (!yearRange) {
            showNotification('请先选择年代范围');
            return;
        }

        var keyword = encodeYearRangeKeyword(yearRange);
        if (!keyword) {
            showNotification('年代格式不正确，请重新选择');
            return;
        }

        openQiaopiModal(yearRange + '（查询关键字：' + keyword + '）');
        setQiaopiModalState('loading');

        fetch(API_BASE + '/qiaopi/search?keyword=' + encodeURIComponent(keyword), {
            method: 'GET'
        })
        .then(function(response) {
            if (!response.ok) {
                throw new Error('HTTP ' + response.status);
            }
            return response.json();
        })
        .then(function(list) {
            if (!Array.isArray(list) || list.length === 0) {
                setQiaopiModalState('empty');
                return;
            }
            renderQiaopiImages(list);
            setQiaopiModalState('list');
        })
        .catch(function(err) {
            console.error('侨批检索失败:', err);
            showNotification('侨批检索失败，请稍后重试');
            setQiaopiModalState('empty');
        });
    });
}

if (qiaopiModalClose) {
    qiaopiModalClose.addEventListener('click', closeQiaopiModal);
}

if (qiaopiModal) {
    qiaopiModal.addEventListener('click', function(e) {
        if (e.target === qiaopiModal) {
            closeQiaopiModal();
        }
    });
}

window.addEventListener('keydown', function(e) {
    if (e.key === 'Escape' && qiaopiModal && !qiaopiModal.classList.contains('hidden')) {
        closeQiaopiModal();
    }
});

// ===== 通知提示功能 =====
function showNotification(message) {
    var notification = document.querySelector('.custom-notification');

    if (!notification) {
        notification = document.createElement('div');
        notification.className = 'custom-notification fixed bottom-4 right-4 bg-dark text-white px-4 py-2 rounded-lg shadow-lg z-50 transform translate-y-20 opacity-0 transition-all duration-300';
        document.body.appendChild(notification);
    }

    notification.textContent = message;

    setTimeout(function() {
        notification.classList.remove('translate-y-20', 'opacity-0');
        notification.classList.add('translate-y-0', 'opacity-100');
    }, 10);

    setTimeout(function() {
        notification.classList.remove('translate-y-0', 'opacity-100');
        notification.classList.add('translate-y-20', 'opacity-0');
    }, 3000);
}
