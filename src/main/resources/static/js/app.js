// 全局变量
let currentUser = null;
let currentToken = null;
let currentPage = 1;
let currentMovieId = null;

// API 基础配置
const API_BASE = '';

// 工具函数
const utils = {
    // 显示加载动画
    showLoading() {
        document.getElementById('loading').style.display = 'flex';
    },

    // 隐藏加载动画
    hideLoading() {
        document.getElementById('loading').style.display = 'none';
    },

    // 显示消息提示
    showToast(message, type = 'info') {
        const toast = document.getElementById('toast');
        const icon = toast.querySelector('.toast-icon');
        const messageEl = toast.querySelector('.toast-message');
        
        // 设置图标
        const icons = {
            success: 'fas fa-check-circle',
            error: 'fas fa-exclamation-circle',
            warning: 'fas fa-exclamation-triangle',
            info: 'fas fa-info-circle'
        };
        icon.className = icons[type] || icons.info;
        
        messageEl.textContent = message;
        toast.className = `toast ${type} show`;
        
        setTimeout(() => {
            toast.classList.remove('show');
        }, 3000);
    },

    // 格式化日期
    formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('zh-CN');
    },

    // 格式化评分
    formatRating(score) {
        return score ? score.toFixed(1) : '0.0';
    },

    // 生成星级显示
    generateStars(score) {
        const fullStars = Math.floor(score);
        const hasHalfStar = score % 1 >= 0.5;
        let stars = '';
        
        for (let i = 0; i < fullStars; i++) {
            stars += '<i class="fas fa-star"></i>';
        }
        if (hasHalfStar) {
            stars += '<i class="fas fa-star-half-alt"></i>';
        }
        const emptyStars = 5 - Math.ceil(score);
        for (let i = 0; i < emptyStars; i++) {
            stars += '<i class="far fa-star"></i>';
        }
        return stars;
    }
};

// API 请求函数
const api = {
    // 通用请求方法
    async request(url, options = {}) {
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        };

        if (currentToken) {
            config.headers['Authorization'] = `Bearer ${currentToken}`;
        }

        try {
            const response = await fetch(API_BASE + url, config);
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || '请求失败');
            }

            return data;
        } catch (error) {
            console.error('API请求错误:', error);
            throw error;
        }
    },

    // 用户认证
    async login(username, password) {
        return this.request('/movie/userAccount/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
    },

    async register(userData) {
        return this.request('/movie/userAccount/register', {
            method: 'POST',
            body: JSON.stringify(userData)
        });
    },

    async logout() {
        return this.request('/movie/userAccount/logout', {
            method: 'POST'
        });
    },

    // 电影相关
    async getMovies(page = 1, pageSize = 10, title = '', genres = '') {
        const params = new URLSearchParams({
            pageNum: page,
            pageSize: pageSize
        });
        if (title) params.append('title', title);
        if (genres) params.append('genres', genres);
        
        return this.request(`/movie/movies?${params}`);
    },

    async getMovie(id) {
        return this.request(`/movie/movies/${id}`);
    },

    async createMovie(movieData) {
        return this.request('/movie/movies', {
            method: 'POST',
            body: JSON.stringify(movieData)
        });
    },

    async updateMovie(movieData) {
        return this.request('/movie/movies', {
            method: 'PUT',
            body: JSON.stringify(movieData)
        });
    },

    async deleteMovie(id) {
        return this.request(`/movie/movies/${id}`, {
            method: 'DELETE'
        });
    },

    // 评分相关
    async rateMovie(movieId, score) {
        return this.request('/movie/ratings', {
            method: 'POST',
            headers: {
                'X-User-Id': currentUser.id
            },
            body: JSON.stringify({ movieId, score })
        });
    },

    async getUserRatings(userId) {
        return this.request(`/movie/ratings/user/${userId}`);
    },

    async getMovieRatings(movieId) {
        return this.request(`/movie/ratings/movie/${movieId}`);
    },

    async getMovieRatingStats(movieId) {
        return this.request(`/movie/ratings/movie/${movieId}/stats`);
    },

    // 评论相关
    async createReview(movieId, content) {
        return this.request('/movie/reviews', {
            method: 'POST',
            headers: {
                'X-User-Id': currentUser.id
            },
            body: JSON.stringify({ movieId, content })
        });
    },

    async updateReview(reviewId, content) {
        return this.request('/movie/reviews', {
            method: 'PUT',
            headers: {
                'X-User-Id': currentUser.id
            },
            body: JSON.stringify({ id: reviewId, content })
        });
    },

    async deleteReview(reviewId) {
        return this.request(`/movie/reviews/${reviewId}`, {
            method: 'DELETE',
            headers: {
                'X-User-Id': currentUser.id
            }
        });
    },

    async getUserReviews(userId) {
        return this.request(`/movie/reviews/user/${userId}`);
    },

    async getMovieReviews(movieId) {
        return this.request(`/movie/reviews/movie/${movieId}`);
    },

    // 推荐相关
    async getPopularMovies() {
        return this.request('/movie/recommendations/popular');
    },

    async getGenderPreferences(gender) {
        return this.request(`/movie/recommendations/gender/${gender}`);
    },

    async getAgeGroupAnalysis(movieId) {
        return this.request('/movie/recommendations/age-analysis', {
            method: 'POST',
            body: JSON.stringify({ movieId })
        });
    },

    async getGenreTopMovies(genre) {
        return this.request(`/movie/recommendations/genre/${genre}`);
    },

    async getAllRecommendationStats() {
        return this.request('/movie/recommendations/stats');
    },

    async getAllGenres() {
        return this.request('/movie/recommendations/genres');
    }
};

// ECharts 图表管理器
const chartManager = {
    charts: {},
    
    // 初始化图表
    initChart(chartId, options) {
        const chartDom = document.getElementById(chartId);
        if (!chartDom) return null;
        
        const chart = echarts.init(chartDom);
        chart.setOption(options);
        
        // 响应式调整
        window.addEventListener('resize', () => {
            chart.resize();
        });
        
        this.charts[chartId] = chart;
        return chart;
    },
    
    // 热门电影柱状图
    createPopularMoviesChart(movies) {
        if (!movies || movies.length === 0) return;
        
        const chartData = movies.slice(0, 10); // 取前10部
        const movieNames = chartData.map(movie => 
            movie.movieTitle.length > 15 ? 
            movie.movieTitle.substring(0, 15) + '...' : 
            movie.movieTitle
        );
        const ratingCounts = chartData.map(movie => movie.ratingCount);
        const avgRatings = chartData.map(movie => movie.averageRating);
        
        const options = {
            title: {
                text: '评价次数最多的10部电影',
                left: 'center',
                textStyle: {
                    color: '#333',
                    fontSize: 16
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow'
                },
                formatter: function(params) {
                    const dataIndex = params[0].dataIndex;
                    const movie = chartData[dataIndex];
                    return `
                        <strong>${movie.movieTitle}</strong><br/>
                        评分次数: ${movie.ratingCount}<br/>
                        平均评分: ${movie.averageRating}分
                    `;
                }
            },
            legend: {
                data: ['评分次数', '平均评分'],
                top: 30
            },
            xAxis: {
                type: 'category',
                data: movieNames,
                axisLabel: {
                    rotate: 45,
                    fontSize: 10
                }
            },
            yAxis: [
                {
                    type: 'value',
                    name: '评分次数',
                    position: 'left',
                    axisLabel: {
                        formatter: '{value}'
                    }
                },
                {
                    type: 'value',
                    name: '平均评分',
                    position: 'right',
                    min: 0,
                    max: 5,
                    axisLabel: {
                        formatter: '{value}分'
                    }
                }
            ],
            series: [
                {
                    name: '评分次数',
                    type: 'bar',
                    data: ratingCounts,
                    itemStyle: {
                        color: '#667eea'
                    },
                    barWidth: '40%'
                },
                {
                    name: '平均评分',
                    type: 'line',
                    yAxisIndex: 1,
                    data: avgRatings,
                    itemStyle: {
                        color: '#f39c12'
                    },
                    lineStyle: {
                        width: 3
                    },
                    symbol: 'circle',
                    symbolSize: 6
                }
            ],
            grid: {
                left: '3%',
                right: '4%',
                bottom: '15%',
                top: '15%',
                containLabel: true
            }
        };
        
        this.initChart('popular-movies-chart', options);
    },
    
    // 性别偏好对比图
    createGenderComparisonChart(malePrefs, femalePrefs) {
        const chartData = {
            male: malePrefs.slice(0, 10),
            female: femalePrefs.slice(0, 10)
        };
        
        // 获取共同的电影进行对比
        const commonMovies = [];
        const maleMovies = new Set(chartData.male.map(m => m.movieTitle));
        const femaleMovies = new Set(chartData.female.map(m => m.movieTitle));
        
        for (const movie of chartData.male) {
            if (femaleMovies.has(movie.movieTitle)) {
                const femaleMovie = chartData.female.find(m => m.movieTitle === movie.movieTitle);
                if (femaleMovie) {
                    commonMovies.push({
                        title: movie.movieTitle,
                        maleRating: movie.averageRating,
                        femaleRating: femaleMovie.averageRating
                    });
                }
            }
        }
        
        if (commonMovies.length === 0) {
            // 如果没有共同电影，显示各自的前5部
            const topMovies = [
                ...chartData.male.slice(0, 5),
                ...chartData.female.slice(0, 5)
            ];
            this.createGenderSeparateChart(topMovies);
            return;
        }
        
        const movieNames = commonMovies.map(m => 
            m.title.length > 12 ? m.title.substring(0, 12) + '...' : m.title
        );
        const maleRatings = commonMovies.map(m => m.maleRating);
        const femaleRatings = commonMovies.map(m => m.femaleRating);
        
        const options = {
            title: {
                text: '男女评分对比',
                left: 'center',
                textStyle: {
                    color: '#333',
                    fontSize: 16
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow'
                }
            },
            legend: {
                data: ['男性评分', '女性评分'],
                top: 30
            },
            xAxis: {
                type: 'category',
                data: movieNames,
                axisLabel: {
                    rotate: 45,
                    fontSize: 10
                }
            },
            yAxis: {
                type: 'value',
                name: '评分',
                min: 0,
                max: 5,
                axisLabel: {
                    formatter: '{value}分'
                }
            },
            series: [
                {
                    name: '男性评分',
                    type: 'bar',
                    data: maleRatings,
                    itemStyle: {
                        color: '#3498db'
                    }
                },
                {
                    name: '女性评分',
                    type: 'bar',
                    data: femaleRatings,
                    itemStyle: {
                        color: '#e74c3c'
                    }
                }
            ],
            grid: {
                left: '3%',
                right: '4%',
                bottom: '15%',
                top: '15%',
                containLabel: true
            }
        };
        
        this.initChart('gender-comparison-chart', options);
    },
    
    // 性别分别显示图表
    createGenderSeparateChart(movies) {
        const movieNames = movies.map(m => 
            m.movieTitle.length > 12 ? m.movieTitle.substring(0, 12) + '...' : m.movieTitle
        );
        const ratings = movies.map(m => m.averageRating);
        const colors = movies.map(m => m.gender === 'M' ? '#3498db' : '#e74c3c');
        
        const options = {
            title: {
                text: '性别偏好电影评分',
                left: 'center',
                textStyle: {
                    color: '#333',
                    fontSize: 16
                }
            },
            tooltip: {
                trigger: 'axis',
                axisPointer: {
                    type: 'shadow'
                }
            },
            xAxis: {
                type: 'category',
                data: movieNames,
                axisLabel: {
                    rotate: 45,
                    fontSize: 10
                }
            },
            yAxis: {
                type: 'value',
                name: '评分',
                min: 0,
                max: 5,
                axisLabel: {
                    formatter: '{value}分'
                }
            },
            series: [{
                name: '评分',
                type: 'bar',
                data: ratings.map((rating, index) => ({
                    value: rating,
                    itemStyle: {
                        color: colors[index]
                    }
                })),
                barWidth: '60%'
            }],
            grid: {
                left: '3%',
                right: '4%',
                bottom: '15%',
                top: '15%',
                containLabel: true
            }
        };
        
        this.initChart('gender-comparison-chart', options);
    },
    
    // 年龄段分析饼图
    createAgeAnalysisChart(analysis) {
        if (!analysis || !analysis.ageGroupStats || analysis.ageGroupStats.length === 0) {
            return;
        }
        
        const data = analysis.ageGroupStats.map(stat => ({
            name: stat.ageGroup,
            value: stat.averageRating,
            count: stat.ratingCount
        }));
        
        const options = {
            title: {
                text: `《${analysis.movieTitle}》年龄段评分分布`,
                left: 'center',
                textStyle: {
                    color: '#333',
                    fontSize: 16
                }
            },
            tooltip: {
                trigger: 'item',
                formatter: function(params) {
                    return `
                        <strong>${params.name}</strong><br/>
                        平均评分: ${params.value}分<br/>
                        评分人数: ${params.data.count}人
                    `;
                }
            },
            legend: {
                orient: 'vertical',
                left: 'left',
                top: 'middle'
            },
            series: [{
                name: '年龄段评分',
                type: 'pie',
                radius: ['40%', '70%'],
                center: ['60%', '50%'],
                data: data,
                emphasis: {
                    itemStyle: {
                        shadowBlur: 10,
                        shadowOffsetX: 0,
                        shadowColor: 'rgba(0, 0, 0, 0.5)'
                    }
                },
                label: {
                    formatter: '{b}: {c}分'
                }
            }]
        };
        
        this.initChart('age-analysis-chart', options);
    },
    
    // 类型排行雷达图
    createGenreRankingChart(genre, movies) {
        if (!movies || movies.length === 0) return;
        
        // 取前5部电影
        const topMovies = movies.slice(0, 5);
        const movieNames = topMovies.map(m => m.movieTitle);
        const ratings = topMovies.map(m => m.averageRating);
        const counts = topMovies.map(m => m.ratingCount);
        
        // 标准化数据到0-5范围
        const maxCount = Math.max(...counts);
        const normalizedCounts = counts.map(count => (count / maxCount) * 5);
        
        const options = {
            title: {
                text: `${genre} 类型电影排行`,
                left: 'center',
                textStyle: {
                    color: '#333',
                    fontSize: 16
                }
            },
            tooltip: {
                trigger: 'item',
                formatter: function(params) {
                    const index = params.dataIndex;
                    const movie = topMovies[index];
                    return `
                        <strong>${movie.movieTitle}</strong><br/>
                        平均评分: ${movie.averageRating}分<br/>
                        评分人数: ${movie.ratingCount}人
                    `;
                }
            },
            legend: {
                data: ['平均评分', '评分人数(标准化)'],
                top: 30
            },
            radar: {
                indicator: movieNames.map(name => ({
                    name: name.length > 8 ? name.substring(0, 8) + '...' : name,
                    max: 5
                }))
            },
            series: [{
                name: `${genre} 类型电影`,
                type: 'radar',
                data: [
                    {
                        value: ratings,
                        name: '平均评分',
                        itemStyle: {
                            color: '#667eea'
                        }
                    },
                    {
                        value: normalizedCounts,
                        name: '评分人数(标准化)',
                        itemStyle: {
                            color: '#f39c12'
                        }
                    }
                ]
            }]
        };
        
        this.initChart('genre-ranking-chart', options);
    },
    
    // 销毁所有图表
    disposeAll() {
        Object.values(this.charts).forEach(chart => {
            if (chart && !chart.isDisposed()) {
                chart.dispose();
            }
        });
        this.charts = {};
    }
};

// 页面管理
const pageManager = {
    showPage(pageId) {
        // 清理图表
        chartManager.disposeAll();
        
        // 隐藏所有页面
        document.querySelectorAll('.page').forEach(page => {
            page.classList.remove('active');
        });
        
        // 显示目标页面
        const targetPage = document.getElementById(pageId + '-page');
        if (targetPage) {
            targetPage.classList.add('active');
        }
        
        // 更新导航状态
        this.updateNavigation();
        
        // 页面特定的初始化
        this.initPage(pageId);
    },

    updateNavigation() {
        const isLoggedIn = currentUser !== null;
        
        document.getElementById('login-link').style.display = isLoggedIn ? 'none' : 'flex';
        document.getElementById('profile-link').style.display = isLoggedIn ? 'flex' : 'none';
        document.getElementById('logout-link').style.display = isLoggedIn ? 'flex' : 'none';
        document.getElementById('add-movie-btn').style.display = isLoggedIn ? 'block' : 'none';
    },

    initPage(pageId) {
        switch (pageId) {
            case 'movies':
                this.loadMovies();
                break;
            case 'profile':
                if (currentUser) {
                    this.loadUserProfile();
                }
                break;
            case 'recommendations':
                this.loadRecommendationData();
                break;
        }
    },

    async loadMovies() {
        try {
            utils.showLoading();
            const data = await api.getMovies(currentPage, 12);
            this.renderMovies(data.records || []);
            this.renderPagination(data);
        } catch (error) {
            utils.showToast('加载电影列表失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    renderMovies(movies) {
        const grid = document.getElementById('movies-grid');
        if (!grid) return;

        if (movies.length === 0) {
            grid.innerHTML = '<p class="text-center">暂无电影数据</p>';
            return;
        }

        grid.innerHTML = movies.map(movie => `
            <div class="movie-card">
                <div class="movie-poster" onclick="showMovieDetail(${movie.id})">
                    ${movie.posterUrl ? 
                        `<img src="${movie.posterUrl}" alt="${movie.title}" onerror="this.style.display='none'">` :
                        '<i class="fas fa-film"></i>'
                    }
                </div>
                <div class="movie-info">
                    <h3 class="movie-title" onclick="showMovieDetail(${movie.id})">${movie.title}</h3>
                    <p class="movie-genres">${movie.genres || '未分类'}</p>
                    <div class="movie-rating">
                        <i class="fas fa-star"></i>
                        <span>${utils.formatRating(movie.averageRating || 0)}</span>
                        <span class="rating-count">(${movie.ratingCount || 0}人评分)</span>
                    </div>
                    ${currentUser ? `
                        <div class="movie-actions">
                            <button class="btn btn-sm btn-primary" onclick="showEditMovieModal(${movie.id})" title="编辑电影">
                                <i class="fas fa-edit"></i>
                            </button>
                            <button class="btn btn-sm btn-danger" onclick="showDeleteMovieModal(${movie.id}, '${movie.title}')" title="删除电影">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    ` : ''}
                </div>
            </div>
        `).join('');
    },

    renderPagination(data) {
        const pagination = document.getElementById('pagination');
        if (!pagination) return;

        const totalPages = Math.ceil(data.total / data.size);
        if (totalPages <= 1) {
            pagination.innerHTML = '';
            return;
        }

        let html = '';
        
        // 上一页
        html += `<button ${currentPage <= 1 ? 'disabled' : ''} onclick="changePage(${currentPage - 1})">上一页</button>`;
        
        // 页码
        for (let i = 1; i <= totalPages; i++) {
            if (i === currentPage) {
                html += `<button class="active">${i}</button>`;
            } else {
                html += `<button onclick="changePage(${i})">${i}</button>`;
            }
        }
        
        // 下一页
        html += `<button ${currentPage >= totalPages ? 'disabled' : ''} onclick="changePage(${currentPage + 1})">下一页</button>`;
        
        pagination.innerHTML = html;
    },

    async loadUserProfile() {
        try {
            utils.showLoading();
            const [ratings, reviews] = await Promise.all([
                api.getUserRatings(currentUser.id),
                api.getUserReviews(currentUser.id)
            ]);
            
            this.renderUserRatings(ratings);
            this.renderUserReviews(reviews);
        } catch (error) {
            utils.showToast('加载用户信息失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    renderUserRatings(ratings) {
        const container = document.getElementById('user-ratings');
        if (!container) return;

        if (ratings.length === 0) {
            container.innerHTML = '<p>暂无评分记录</p>';
            return;
        }

        container.innerHTML = ratings.map(rating => `
            <div class="rating-item">
                <div class="rating-item-info">
                    <div class="rating-item-title">电影ID: ${rating.movieId}</div>
                    <div class="rating-item-meta">
                        评分: ${utils.formatRating(rating.score)} | 
                        时间: ${utils.formatDate(rating.ratedAt)}
                    </div>
                </div>
            </div>
        `).join('');
    },

    renderUserReviews(reviews) {
        const container = document.getElementById('user-reviews');
        if (!container) return;

        if (reviews.length === 0) {
            container.innerHTML = '<p>暂无评论记录</p>';
            return;
        }

        container.innerHTML = reviews.map(review => `
            <div class="review-item">
                <div class="review-item-info">
                    <div class="review-item-title">${review.movieTitle || '电影ID: ' + review.movieId}</div>
                    <div class="review-item-meta">
                        时间: ${utils.formatDate(review.createdAt)}
                    </div>
                    <div class="review-content">${review.content}</div>
                </div>
            </div>
        `).join('');
    },

    async loadRecommendationData() {
        try {
            utils.showLoading();
            
            // 加载热门电影
            await this.loadPopularMovies();
            
            // 加载性别偏好
            await this.loadGenderPreferences();
            
            // 加载电影列表用于年龄段分析
            await this.loadMoviesForAgeAnalysis();
            
            // 加载类型列表
            await this.loadGenres();
            
        } catch (error) {
            utils.showToast('加载推荐数据失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    async loadPopularMovies() {
        try {
            const popularMovies = await api.getPopularMovies();
            this.renderPopularMovies(popularMovies);
            // 创建图表
            chartManager.createPopularMoviesChart(popularMovies);
        } catch (error) {
            console.error('加载热门电影失败:', error);
        }
    },

    renderPopularMovies(movies) {
        const grid = document.getElementById('popular-movies-grid');
        if (!grid) return;

        if (movies.length === 0) {
            grid.innerHTML = '<p class="text-center">暂无数据</p>';
            return;
        }

        grid.innerHTML = movies.map((movie, index) => `
            <div class="stat-card">
                <div class="stat-card-header">
                    <h4 class="stat-card-title">${movie.movieTitle}</h4>
                    <span class="stat-card-rank">#${index + 1}</span>
                </div>
                <div class="stat-card-meta">
                    <div class="stat-card-rating">
                        <i class="fas fa-star"></i>
                        <span>${utils.formatRating(movie.averageRating)}</span>
                    </div>
                    <div class="stat-card-count">
                        <i class="fas fa-users"></i>
                        <span>${movie.ratingCount}人评分</span>
                    </div>
                </div>
            </div>
        `).join('');
    },

    async loadGenderPreferences() {
        try {
            const [malePrefs, femalePrefs] = await Promise.all([
                api.getGenderPreferences('M'),
                api.getGenderPreferences('F')
            ]);
            
            this.renderGenderPreferences('male', malePrefs);
            this.renderGenderPreferences('female', femalePrefs);
            // 创建性别对比图表
            chartManager.createGenderComparisonChart(malePrefs, femalePrefs);
        } catch (error) {
            console.error('加载性别偏好失败:', error);
        }
    },

    renderGenderPreferences(gender, preferences) {
        const grid = document.getElementById(`${gender}-preferences-grid`);
        if (!grid) return;

        if (preferences.length === 0) {
            grid.innerHTML = '<p class="text-center">暂无数据</p>';
            return;
        }

        grid.innerHTML = preferences.map((pref, index) => `
            <div class="stat-card">
                <div class="stat-card-header">
                    <h4 class="stat-card-title">${pref.movieTitle}</h4>
                    <span class="stat-card-rank">#${index + 1}</span>
                </div>
                <div class="stat-card-meta">
                    <div class="stat-card-rating">
                        <i class="fas fa-star"></i>
                        <span>${utils.formatRating(pref.averageRating)}</span>
                    </div>
                    <div class="stat-card-count">
                        <i class="fas fa-users"></i>
                        <span>${pref.ratingCount}人评分</span>
                    </div>
                </div>
            </div>
        `).join('');
    },

    async loadMoviesForAgeAnalysis() {
        try {
            const movies = await api.getMovies(1, 1000); // 获取所有电影
            const select = document.getElementById('age-analysis-movie');
            if (select) {
                select.innerHTML = '<option value="">请选择电影</option>' +
                    movies.records.map(movie => 
                        `<option value="${movie.id}">${movie.title}</option>`
                    ).join('');
            }
        } catch (error) {
            console.error('加载电影列表失败:', error);
        }
    },

    async loadGenres() {
        try {
            const genres = await api.getAllGenres();
            const select = document.getElementById('genre-select');
            if (select) {
                select.innerHTML = '<option value="">请选择类型</option>' +
                    genres.map(genre => 
                        `<option value="${genre}">${genre}</option>`
                    ).join('');
            }
        } catch (error) {
            console.error('加载类型列表失败:', error);
        }
    }
};

// 认证管理
const authManager = {
    async login(username, password) {
        try {
            utils.showLoading();
            const response = await api.login(username, password);
            
            currentUser = {
                id: response.userId,
                username: response.username
            };
            currentToken = response.token;
            
            // 保存到本地存储
            localStorage.setItem('user', JSON.stringify(currentUser));
            localStorage.setItem('token', currentToken);
            
            utils.showToast('登录成功！', 'success');
            pageManager.showPage('home');
        } catch (error) {
            utils.showToast('登录失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    async register(userData) {
        try {
            utils.showLoading();
            await api.register(userData);
            utils.showToast('注册成功！请登录', 'success');
            showLogin();
        } catch (error) {
            utils.showToast('注册失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    async logout() {
        try {
            if (currentToken) {
                await api.logout();
            }
        } catch (error) {
            console.error('登出请求失败:', error);
        } finally {
            // 清除本地状态
            currentUser = null;
            currentToken = null;
            localStorage.removeItem('user');
            localStorage.removeItem('token');
            
            utils.showToast('已退出登录', 'info');
            pageManager.showPage('home');
        }
    },

    // 从本地存储恢复登录状态
    restoreSession() {
        const savedUser = localStorage.getItem('user');
        const savedToken = localStorage.getItem('token');
        
        if (savedUser && savedToken) {
            currentUser = JSON.parse(savedUser);
            currentToken = savedToken;
        }
    }
};

// 电影详情管理
const movieDetailManager = {
    async showMovieDetail(movieId) {
        currentMovieId = movieId;
        pageManager.showPage('movie-detail');
        
        try {
            utils.showLoading();
            const [movie, stats, reviews] = await Promise.all([
                api.getMovie(movieId),
                api.getMovieRatingStats(movieId),
                api.getMovieReviews(movieId)
            ]);
            
            this.renderMovieDetail(movie, stats, reviews);
        } catch (error) {
            utils.showToast('加载电影详情失败: ' + error.message, 'error');
        } finally {
            utils.hideLoading();
        }
    },

    renderMovieDetail(movie, stats, reviews) {
        const container = document.getElementById('movie-detail');
        if (!container) return;

        container.innerHTML = `
            <div class="movie-detail-header">
                <div class="movie-detail-poster">
                    ${movie.posterUrl ? 
                        `<img src="${movie.posterUrl}" alt="${movie.title}" onerror="this.style.display='none'">` :
                        '<i class="fas fa-film"></i>'
                    }
                </div>
                <div class="movie-detail-info">
                    <h1 class="movie-detail-title">${movie.title}</h1>
                    <div class="movie-detail-meta">
                        <span><i class="fas fa-tags"></i> ${movie.genres || '未分类'}</span>
                        <span><i class="fas fa-calendar"></i> ${movie.releaseDate ? utils.formatDate(movie.releaseDate) : '未知'}</span>
                    </div>
                    <div class="movie-detail-brief">
                        ${movie.brief || '暂无简介'}
                    </div>
                    <div class="movie-actions">
                        <button class="btn btn-primary" onclick="showRatingModal()">
                            <i class="fas fa-star"></i> 评分
                        </button>
                        <button class="btn btn-secondary" onclick="showReviewModal()">
                            <i class="fas fa-comment"></i> 评论
                        </button>
                    </div>
                </div>
            </div>
            
            <div class="rating-section">
                <h3>评分统计</h3>
                <div class="rating-stats">
                    <div class="rating-stat">
                        <div class="rating-stat-value">${utils.formatRating(stats.averageRating || 0)}</div>
                        <div class="rating-stat-label">平均评分</div>
                    </div>
                    <div class="rating-stat">
                        <div class="rating-stat-value">${stats.ratingCount || 0}</div>
                        <div class="rating-stat-label">评分人数</div>
                    </div>
                    <div class="rating-stat">
                        <div class="rating-stat-value">${utils.formatRating(stats.maxRating || 0)}</div>
                        <div class="rating-stat-label">最高评分</div>
                    </div>
                    <div class="rating-stat">
                        <div class="rating-stat-value">${utils.formatRating(stats.minRating || 0)}</div>
                        <div class="rating-stat-label">最低评分</div>
                    </div>
                </div>
            </div>
            
            <div class="reviews-section">
                <h3>用户评论</h3>
                <div class="reviews-list">
                    ${reviews.length === 0 ? '<p>暂无评论</p>' : reviews.map(review => `
                        <div class="review-item">
                            <div class="review-header">
                                <span class="review-author">${review.username || '匿名用户'}</span>
                                <span class="review-date">${utils.formatDate(review.createdAt)}</span>
                            </div>
                            <div class="review-content">${review.content}</div>
                        </div>
                    `).join('')}
                </div>
            </div>
        `;
    }
};

// 模态框管理
const modalManager = {
    showModal(title, content) {
        document.getElementById('modal-title').textContent = title;
        document.getElementById('modal-body').innerHTML = content;
        document.getElementById('modal-overlay').style.display = 'flex';
    },

    closeModal() {
        document.getElementById('modal-overlay').style.display = 'none';
    }
};

// 全局函数
function showPage(pageId) {
    pageManager.showPage(pageId);
}

function showLogin() {
    pageManager.showPage('login');
}

function showRegister() {
    pageManager.showPage('register');
}

function logout() {
    authManager.logout();
}

function changePage(page) {
    currentPage = page;
    pageManager.loadMovies();
}

function showMovieDetail(movieId) {
    movieDetailManager.showMovieDetail(movieId);
}

function showProfileTab(tab) {
    // 更新菜单状态
    document.querySelectorAll('.profile-menu-item').forEach(item => {
        item.classList.remove('active');
    });
    event.target.classList.add('active');
    
    // 显示对应标签页
    document.querySelectorAll('.profile-tab').forEach(tab => {
        tab.classList.remove('active');
    });
    document.getElementById('profile-' + tab).classList.add('active');
}

// 推荐页面标签页管理
function showRecommendationTab(tab) {
    // 更新标签按钮状态
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    event.target.classList.add('active');
    
    // 显示对应内容
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    document.getElementById('recommendation-' + tab).classList.add('active');
}

function showGenderTab(gender) {
    // 更新性别标签按钮状态
    document.querySelectorAll('.gender-tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    event.target.classList.add('active');
    
    // 显示对应内容
    document.querySelectorAll('.gender-content').forEach(content => {
        content.classList.remove('active');
    });
    document.getElementById('gender-' + gender).classList.add('active');
}

// 年龄段分析
async function loadAgeAnalysis() {
    const movieId = document.getElementById('age-analysis-movie').value;
    if (!movieId) {
        document.getElementById('age-analysis-results').innerHTML = '';
        return;
    }
    
    try {
        utils.showLoading();
        const analysis = await api.getAgeGroupAnalysis(parseInt(movieId));
        renderAgeAnalysis(analysis);
    } catch (error) {
        utils.showToast('加载年龄段分析失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function renderAgeAnalysis(analysis) {
    const container = document.getElementById('age-analysis-results');
    if (!container) return;
    
    if (!analysis || !analysis.ageGroupStats || analysis.ageGroupStats.length === 0) {
        container.innerHTML = '<p class="text-center">暂无数据</p>';
        return;
    }
    
    // 创建饼图
    chartManager.createAgeAnalysisChart(analysis);
    
    // 保留原有的网格显示
    const existingChart = container.querySelector('.age-group-chart');
    if (!existingChart) {
        const gridContainer = document.createElement('div');
        gridContainer.className = 'age-group-chart';
        gridContainer.innerHTML = analysis.ageGroupStats.map(stat => `
            <div class="age-group-item">
                <div class="age-group-label">${stat.ageGroup}</div>
                <div class="age-group-rating">${utils.formatRating(stat.averageRating)}</div>
                <div class="age-group-count">${stat.ratingCount}人评分</div>
            </div>
        `).join('');
        container.appendChild(gridContainer);
    }
}

// 类型排行
async function loadGenreRanking() {
    const genre = document.getElementById('genre-select').value;
    if (!genre) {
        document.getElementById('genre-ranking-results').innerHTML = '';
        return;
    }
    
    try {
        utils.showLoading();
        const topMovies = await api.getGenreTopMovies(genre);
        renderGenreRanking(genre, topMovies);
    } catch (error) {
        utils.showToast('加载类型排行失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function renderGenreRanking(genre, movies) {
    const container = document.getElementById('genre-ranking-results');
    if (!container) return;
    
    if (!movies || movies.length === 0) {
        container.innerHTML = '<p class="text-center">暂无数据</p>';
        return;
    }
    
    // 创建雷达图
    chartManager.createGenreRankingChart(genre, movies);
    
    // 保留原有的列表显示
    const existingList = container.querySelector('.genre-movie-list');
    if (!existingList) {
        const listContainer = document.createElement('div');
        listContainer.className = 'genre-movie-list';
        listContainer.innerHTML = movies.map((movie, index) => `
            <div class="genre-movie-item">
                <div class="genre-movie-title">
                    <span class="rank-badge">#${index + 1}</span>
                    ${movie.movieTitle}
                </div>
                <div class="genre-movie-stats">
                    <div class="genre-movie-rating">
                        <i class="fas fa-star"></i>
                        <span>${utils.formatRating(movie.averageRating)}</span>
                    </div>
                    <div class="genre-movie-count">
                        <i class="fas fa-users"></i>
                        <span>${movie.ratingCount}人评分</span>
                    </div>
                </div>
            </div>
        `).join('');
        container.appendChild(listContainer);
    }
}

function showRatingModal() {
    if (!currentUser) {
        utils.showToast('请先登录', 'warning');
        showLogin();
        return;
    }
    
    const content = `
        <div class="rating-form">
            <label>请为这部电影评分：</label>
            <div class="rating-stars" id="rating-stars">
                <span class="star" data-rating="0.5">☆</span>
                <span class="star" data-rating="1.0">☆</span>
                <span class="star" data-rating="1.5">☆</span>
                <span class="star" data-rating="2.0">☆</span>
                <span class="star" data-rating="2.5">☆</span>
                <span class="star" data-rating="3.0">☆</span>
                <span class="star" data-rating="3.5">☆</span>
                <span class="star" data-rating="4.0">☆</span>
                <span class="star" data-rating="4.5">☆</span>
                <span class="star" data-rating="5.0">☆</span>
            </div>
            <div style="margin-top: 1rem;">
                <button class="btn btn-primary" onclick="submitRating()">提交评分</button>
                <button class="btn btn-secondary" onclick="closeModal()">取消</button>
            </div>
        </div>
    `;
    
    modalManager.showModal('电影评分', content);
    
    // 绑定星级点击事件
    document.querySelectorAll('.star').forEach(star => {
        star.addEventListener('click', function() {
            const rating = parseFloat(this.dataset.rating);
            updateStarDisplay(rating);
        });
    });
}

function updateStarDisplay(rating) {
    document.querySelectorAll('.star').forEach((star, index) => {
        const starRating = parseFloat(star.dataset.rating);
        if (starRating <= rating) {
            star.textContent = '★';
            star.style.color = '#f39c12';
        } else {
            star.textContent = '☆';
            star.style.color = '#ddd';
        }
    });
}

async function submitRating() {
    const selectedStar = document.querySelector('.star[style*="color: rgb(243, 153, 18)"]');
    if (!selectedStar) {
        utils.showToast('请选择评分', 'warning');
        return;
    }
    
    const rating = parseFloat(selectedStar.dataset.rating);
    
    try {
        utils.showLoading();
        await api.rateMovie(currentMovieId, rating);
        utils.showToast('评分成功！', 'success');
        modalManager.closeModal();
        // 重新加载电影详情
        movieDetailManager.showMovieDetail(currentMovieId);
    } catch (error) {
        utils.showToast('评分失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function showReviewModal() {
    if (!currentUser) {
        utils.showToast('请先登录', 'warning');
        showLogin();
        return;
    }
    
    const content = `
        <div class="review-form">
            <label>请写下你的评论：</label>
            <textarea id="review-content" placeholder="分享你的观影感受..." rows="5"></textarea>
            <div style="margin-top: 1rem;">
                <button class="btn btn-primary" onclick="submitReview()">提交评论</button>
                <button class="btn btn-secondary" onclick="closeModal()">取消</button>
            </div>
        </div>
    `;
    
    modalManager.showModal('电影评论', content);
}

function showAddMovieModal() {
    if (!currentUser) {
        utils.showToast('请先登录', 'warning');
        showLogin();
        return;
    }
    
    const content = `
        <form id="add-movie-form" class="movie-form">
            <div class="form-group">
                <label for="movie-title">电影标题 *</label>
                <input type="text" id="movie-title" name="title" required placeholder="请输入电影标题">
            </div>
            
            <div class="form-group">
                <label for="movie-genres">电影类型</label>
                <div class="genre-selector">
                    <input type="text" id="movie-genres" name="genres" placeholder="例如：Action|Comedy|Drama">
                    <div class="genre-tags" id="genre-tags">
                        <span class="genre-tag" data-genre="Action">动作</span>
                        <span class="genre-tag" data-genre="Comedy">喜剧</span>
                        <span class="genre-tag" data-genre="Drama">剧情</span>
                        <span class="genre-tag" data-genre="Romance">爱情</span>
                        <span class="genre-tag" data-genre="Thriller">惊悚</span>
                        <span class="genre-tag" data-genre="Horror">恐怖</span>
                        <span class="genre-tag" data-genre="Sci-Fi">科幻</span>
                        <span class="genre-tag" data-genre="Fantasy">奇幻</span>
                        <span class="genre-tag" data-genre="Animation">动画</span>
                        <span class="genre-tag" data-genre="Documentary">纪录片</span>
                        <span class="genre-tag" data-genre="Crime">犯罪</span>
                        <span class="genre-tag" data-genre="Adventure">冒险</span>
                    </div>
                </div>
                <small class="form-help">点击标签快速选择，多个类型用 | 分隔</small>
            </div>
            
            <div class="form-group">
                <label for="movie-release-date">上映日期</label>
                <input type="date" id="movie-release-date" name="releaseDate">
            </div>
            
            <div class="form-group">
                <label for="movie-brief">剧情简介</label>
                <textarea id="movie-brief" name="brief" rows="4" placeholder="请输入电影简介..."></textarea>
            </div>
            
            <div class="form-group">
                <label for="movie-poster-url">海报地址</label>
                <input type="url" id="movie-poster-url" name="posterUrl" placeholder="https://example.com/poster.jpg">
                <small class="form-help">请输入有效的图片URL地址</small>
            </div>
            
            <div class="form-actions">
                <button type="submit" class="btn btn-primary">
                    <i class="fas fa-plus"></i> 添加电影
                </button>
                <button type="button" class="btn btn-secondary" onclick="closeModal()">取消</button>
            </div>
        </form>
    `;
    
    modalManager.showModal('添加电影', content);
    
    // 绑定表单提交事件
    document.getElementById('add-movie-form').addEventListener('submit', handleAddMovie);
    
    // 绑定类型标签点击事件
    document.querySelectorAll('.genre-tag').forEach(tag => {
        tag.addEventListener('click', function() {
            const genre = this.dataset.genre;
            const input = document.getElementById('movie-genres');
            const currentGenres = input.value.split('|').map(g => g.trim()).filter(g => g);
            
            if (currentGenres.includes(genre)) {
                // 如果已选择，则移除
                const newGenres = currentGenres.filter(g => g !== genre);
                input.value = newGenres.join('|');
                this.classList.remove('selected');
            } else {
                // 如果未选择，则添加
                currentGenres.push(genre);
                input.value = currentGenres.join('|');
                this.classList.add('selected');
            }
        });
    });
}

async function handleAddMovie(e) {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const movieData = {
        title: formData.get('title').trim(),
        genres: formData.get('genres').trim() || null,
        releaseDate: formData.get('releaseDate') || null,
        brief: formData.get('brief').trim() || null,
        posterUrl: formData.get('posterUrl').trim() || null
    };
    
    // 验证必填字段
    if (!movieData.title) {
        utils.showToast('请输入电影标题', 'warning');
        return;
    }
    
    // 验证URL格式
    if (movieData.posterUrl && !isValidUrl(movieData.posterUrl)) {
        utils.showToast('请输入有效的海报地址', 'warning');
        return;
    }
    
    try {
        utils.showLoading();
        await api.createMovie(movieData);
        utils.showToast('电影添加成功！', 'success');
        modalManager.closeModal();
        // 重新加载电影列表
        pageManager.loadMovies();
    } catch (error) {
        utils.showToast('添加电影失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function isValidUrl(string) {
    try {
        new URL(string);
        return true;
    } catch (_) {
        return false;
    }
}

function showEditMovieModal(movieId) {
    if (!currentUser) {
        utils.showToast('请先登录', 'warning');
        showLogin();
        return;
    }
    
    // 获取电影信息
    api.getMovie(movieId).then(movie => {
        const content = `
            <form id="edit-movie-form" class="movie-form">
                <input type="hidden" id="edit-movie-id" value="${movie.id}">
                
                <div class="form-group">
                    <label for="edit-movie-title">电影标题 *</label>
                    <input type="text" id="edit-movie-title" name="title" required value="${movie.title || ''}" placeholder="请输入电影标题">
                </div>
                
                <div class="form-group">
                    <label for="edit-movie-genres">电影类型</label>
                    <div class="genre-selector">
                        <input type="text" id="edit-movie-genres" name="genres" value="${movie.genres || ''}" placeholder="例如：Action|Comedy|Drama">
                        <div class="genre-tags" id="edit-genre-tags">
                            <span class="genre-tag" data-genre="Action">动作</span>
                            <span class="genre-tag" data-genre="Comedy">喜剧</span>
                            <span class="genre-tag" data-genre="Drama">剧情</span>
                            <span class="genre-tag" data-genre="Romance">爱情</span>
                            <span class="genre-tag" data-genre="Thriller">惊悚</span>
                            <span class="genre-tag" data-genre="Horror">恐怖</span>
                            <span class="genre-tag" data-genre="Sci-Fi">科幻</span>
                            <span class="genre-tag" data-genre="Fantasy">奇幻</span>
                            <span class="genre-tag" data-genre="Animation">动画</span>
                            <span class="genre-tag" data-genre="Documentary">纪录片</span>
                            <span class="genre-tag" data-genre="Crime">犯罪</span>
                            <span class="genre-tag" data-genre="Adventure">冒险</span>
                        </div>
                    </div>
                    <small class="form-help">点击标签快速选择，多个类型用 | 分隔</small>
                </div>
                
                <div class="form-group">
                    <label for="edit-movie-release-date">上映日期</label>
                    <input type="date" id="edit-movie-release-date" name="releaseDate" value="${movie.releaseDate ? movie.releaseDate.split('T')[0] : ''}">
                </div>
                
                <div class="form-group">
                    <label for="edit-movie-brief">剧情简介</label>
                    <textarea id="edit-movie-brief" name="brief" rows="4" placeholder="请输入电影简介...">${movie.brief || ''}</textarea>
                </div>
                
                <div class="form-group">
                    <label for="edit-movie-poster-url">海报地址</label>
                    <input type="url" id="edit-movie-poster-url" name="posterUrl" value="${movie.posterUrl || ''}" placeholder="https://example.com/poster.jpg">
                    <small class="form-help">请输入有效的图片URL地址</small>
                </div>
                
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        <i class="fas fa-save"></i> 保存修改
                    </button>
                    <button type="button" class="btn btn-secondary" onclick="closeModal()">取消</button>
                </div>
            </form>
        `;
        
        modalManager.showModal('编辑电影', content);
        
        // 绑定表单提交事件
        document.getElementById('edit-movie-form').addEventListener('submit', handleEditMovie);
        
        // 初始化已选择的类型标签
        const currentGenres = movie.genres ? movie.genres.split('|').map(g => g.trim()) : [];
        document.querySelectorAll('#edit-genre-tags .genre-tag').forEach(tag => {
            if (currentGenres.includes(tag.dataset.genre)) {
                tag.classList.add('selected');
            }
        });
        
        // 绑定类型标签点击事件
        document.querySelectorAll('#edit-genre-tags .genre-tag').forEach(tag => {
            tag.addEventListener('click', function() {
                const genre = this.dataset.genre;
                const input = document.getElementById('edit-movie-genres');
                const currentGenres = input.value.split('|').map(g => g.trim()).filter(g => g);
                
                if (currentGenres.includes(genre)) {
                    // 如果已选择，则移除
                    const newGenres = currentGenres.filter(g => g !== genre);
                    input.value = newGenres.join('|');
                    this.classList.remove('selected');
                } else {
                    // 如果未选择，则添加
                    currentGenres.push(genre);
                    input.value = currentGenres.join('|');
                    this.classList.add('selected');
                }
            });
        });
    }).catch(error => {
        utils.showToast('获取电影信息失败: ' + error.message, 'error');
    });
}

async function handleEditMovie(e) {
    e.preventDefault();
    
    const formData = new FormData(e.target);
    const movieId = document.getElementById('edit-movie-id').value;
    const movieData = {
        id: parseInt(movieId),
        title: formData.get('title').trim(),
        genres: formData.get('genres').trim() || null,
        releaseDate: formData.get('releaseDate') || null,
        brief: formData.get('brief').trim() || null,
        posterUrl: formData.get('posterUrl').trim() || null
    };
    
    // 验证必填字段
    if (!movieData.title) {
        utils.showToast('请输入电影标题', 'warning');
        return;
    }
    
    // 验证URL格式
    if (movieData.posterUrl && !isValidUrl(movieData.posterUrl)) {
        utils.showToast('请输入有效的海报地址', 'warning');
        return;
    }
    
    try {
        utils.showLoading();
        await api.updateMovie(movieData);
        utils.showToast('电影信息更新成功！', 'success');
        modalManager.closeModal();
        // 重新加载电影列表
        pageManager.loadMovies();
    } catch (error) {
        utils.showToast('更新电影失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function showDeleteMovieModal(movieId, movieTitle) {
    if (!currentUser) {
        utils.showToast('请先登录', 'warning');
        showLogin();
        return;
    }
    
    const content = `
        <div class="delete-confirm">
            <div class="delete-icon">
                <i class="fas fa-exclamation-triangle"></i>
            </div>
            <h4>确认删除</h4>
            <p>确定要删除电影 <strong>"${movieTitle}"</strong> 吗？</p>
            <p class="delete-warning">此操作不可撤销，将同时删除该电影的所有评分和评论。</p>
            <div class="form-actions">
                <button class="btn btn-danger" onclick="confirmDeleteMovie(${movieId})">
                    <i class="fas fa-trash"></i> 确认删除
                </button>
                <button class="btn btn-secondary" onclick="closeModal()">取消</button>
            </div>
        </div>
    `;
    
    modalManager.showModal('删除电影', content);
}

async function confirmDeleteMovie(movieId) {
    try {
        utils.showLoading();
        await api.deleteMovie(movieId);
        utils.showToast('电影删除成功！', 'success');
        modalManager.closeModal();
        // 重新加载电影列表
        pageManager.loadMovies();
    } catch (error) {
        utils.showToast('删除电影失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

async function submitReview() {
    const content = document.getElementById('review-content').value.trim();
    if (!content) {
        utils.showToast('请输入评论内容', 'warning');
        return;
    }
    
    try {
        utils.showLoading();
        await api.createReview(currentMovieId, content);
        utils.showToast('评论成功！', 'success');
        modalManager.closeModal();
        // 重新加载电影详情
        movieDetailManager.showMovieDetail(currentMovieId);
    } catch (error) {
        utils.showToast('评论失败: ' + error.message, 'error');
    } finally {
        utils.hideLoading();
    }
}

function closeModal() {
    modalManager.closeModal();
}

function toggleMenu() {
    const navMenu = document.getElementById('nav-menu');
    navMenu.classList.toggle('active');
}

// 事件监听器
document.addEventListener('DOMContentLoaded', function() {
    // 恢复登录状态
    authManager.restoreSession();
    
    // 更新导航状态
    pageManager.updateNavigation();
    
    // 绑定表单事件
    document.getElementById('login-form').addEventListener('submit', async function(e) {
        e.preventDefault();
        const formData = new FormData(this);
        const username = formData.get('username');
        const password = formData.get('password');
        await authManager.login(username, password);
    });
    
    document.getElementById('register-form').addEventListener('submit', async function(e) {
        e.preventDefault();
        const formData = new FormData(this);
        const userData = {
            username: formData.get('username'),
            password: formData.get('password'),
            gender: formData.get('gender'),
            age: formData.get('age') ? parseInt(formData.get('age')) : null
        };
        await authManager.register(userData);
    });
    
    // 搜索功能
    const searchInput = document.getElementById('movie-search');
    if (searchInput) {
        let searchTimeout;
        searchInput.addEventListener('input', function() {
            clearTimeout(searchTimeout);
            searchTimeout = setTimeout(() => {
                currentPage = 1;
                pageManager.loadMovies();
            }, 500);
        });
    }
    
    // 更新用户名显示
    if (currentUser) {
        document.getElementById('profile-username').textContent = currentUser.username;
    }
});
