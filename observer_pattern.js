/**
 * 觀察者模式 - JavaScript 實現
 * Observer Pattern Implementation in JavaScript
 */

// 觀察者接口
class Observer {
    /**
     * 更新方法
     * @param {Subject} subject - 主題對象
     */
    update(subject) {
        throw new Error('update() 方法必須被實現');
    }
}

// 主題接口
class Subject {
    constructor() {
        this.observers = [];
    }

    /**
     * 註冊觀察者
     * @param {Observer} observer - 觀察者對象
     */
    attach(observer) {
        if (!this.observers.includes(observer)) {
            this.observers.push(observer);
            console.log(`✓ 已註冊觀察者: ${observer.constructor.name}`);
        }
    }

    /**
     * 移除觀察者
     * @param {Observer} observer - 觀察者對象
     */
    detach(observer) {
        const index = this.observers.indexOf(observer);
        if (index > -1) {
            this.observers.splice(index, 1);
            console.log(`✗ 已移除觀察者: ${observer.constructor.name}`);
        }
    }

    /**
     * 通知所有觀察者
     */
    notify() {
        console.log('\n📢 主題正在通知所有觀察者...');
        for (const observer of this.observers) {
            observer.update(this);
        }
    }
}

// 具體主題：新聞發布者
class NewsPublisher extends Subject {
    constructor(name) {
        super();
        this.name = name;
        this.latestNews = null;
        this.newsCategory = null;
    }

    /**
     * 發布新聞
     * @param {string} news - 新聞內容
     * @param {string} category - 新聞類別
     */
    publishNews(news, category) {
        console.log(`\n📰 [${this.name}] 發布新聞:`);
        console.log(`   類別: ${category}`);
        console.log(`   內容: ${news}`);

        this.latestNews = news;
        this.newsCategory = category;
        this.notify();
    }

    getLatestNews() {
        return {
            news: this.latestNews,
            category: this.newsCategory
        };
    }
}

// 具體觀察者：電子郵件訂閱者
class EmailSubscriber extends Observer {
    constructor(name, email) {
        super();
        this.name = name;
        this.email = email;
    }

    update(subject) {
        const { news, category } = subject.getLatestNews();
        console.log(`📧 [郵件訂閱] ${this.name} (${this.email}):`);
        console.log(`   收到新聞 [${category}]: ${news}`);
    }
}

// 具體觀察者：手機推送訂閱者
class PushNotificationSubscriber extends Observer {
    constructor(deviceId) {
        super();
        this.deviceId = deviceId;
    }

    update(subject) {
        const { news, category } = subject.getLatestNews();
        console.log(`📱 [推送通知] 設備 ${this.deviceId}:`);
        console.log(`   [${category}] ${news.substring(0, 50)}...`);
    }
}

// 具體觀察者：RSS 訂閱者
class RSSSubscriber extends Observer {
    constructor() {
        super();
        this.feedItems = [];
    }

    update(subject) {
        const { news, category } = subject.getLatestNews();
        this.feedItems.push({
            category,
            news,
            timestamp: new Date().toISOString()
        });

        console.log(`📡 [RSS Feed] 更新:`);
        console.log(`   已添加到 RSS 源 (共 ${this.feedItems.length} 條)`);
        console.log(`   最新: [${category}] ${news}`);
    }

    getFeed() {
        return this.feedItems;
    }
}

// 具體觀察者：特定類別訂閱者（只訂閱特定類別的新聞）
class CategorySubscriber extends Observer {
    constructor(name, interestedCategories) {
        super();
        this.name = name;
        this.interestedCategories = interestedCategories;
    }

    update(subject) {
        const { news, category } = subject.getLatestNews();

        if (this.interestedCategories.includes(category)) {
            console.log(`🎯 [類別訂閱] ${this.name}:`);
            console.log(`   收到感興趣的新聞 [${category}]: ${news}`);
        } else {
            console.log(`⊘ [類別訂閱] ${this.name}: 跳過不感興趣的類別 [${category}]`);
        }
    }
}

// 示範程式
function main() {
    console.log('='.repeat(60));
    console.log('觀察者模式示範 - 新聞發布系統');
    console.log('='.repeat(60));

    // 創建新聞發布者（主題）
    const newsPublisher = new NewsPublisher('科技日報');

    // 創建訂閱者（觀察者）
    const emailSub1 = new EmailSubscriber('張三', 'zhangsan@example.com');
    const emailSub2 = new EmailSubscriber('李四', 'lisi@example.com');
    const pushSub = new PushNotificationSubscriber('DEVICE-12345');
    const rssSub = new RSSSubscriber();
    const techSub = new CategorySubscriber('科技愛好者', ['科技', '創新']);
    const sportsSub = new CategorySubscriber('體育迷', ['體育', '健康']);

    // 註冊訂閱者
    console.log('\n--- 階段 1: 註冊訂閱者 ---');
    newsPublisher.attach(emailSub1);
    newsPublisher.attach(emailSub2);
    newsPublisher.attach(pushSub);
    newsPublisher.attach(rssSub);
    newsPublisher.attach(techSub);
    newsPublisher.attach(sportsSub);

    // 發布科技新聞
    console.log('\n' + '='.repeat(60));
    console.log('--- 階段 2: 發布科技新聞 ---');
    newsPublisher.publishNews(
        'AI 技術突破：新型語言模型實現重大進展',
        '科技'
    );

    // 發布體育新聞
    console.log('\n' + '='.repeat(60));
    console.log('--- 階段 3: 發布體育新聞 ---');
    newsPublisher.publishNews(
        '世界盃決賽：激動人心的比賽結果出爐',
        '體育'
    );

    // 移除一個訂閱者
    console.log('\n' + '='.repeat(60));
    console.log('--- 階段 4: 移除郵件訂閱者 ---');
    newsPublisher.detach(emailSub1);

    // 發布財經新聞
    console.log('\n' + '='.repeat(60));
    console.log('--- 階段 5: 發布財經新聞 ---');
    newsPublisher.publishNews(
        '股市今日大漲，投資者信心回升',
        '財經'
    );

    // 顯示 RSS 源
    console.log('\n' + '='.repeat(60));
    console.log('--- RSS Feed 內容 ---');
    const feed = rssSub.getFeed();
    feed.forEach((item, index) => {
        console.log(`${index + 1}. [${item.category}] ${item.news}`);
        console.log(`   時間: ${item.timestamp}`);
    });

    console.log('\n' + '='.repeat(60));
    console.log('示範完成！');
    console.log('='.repeat(60));
}

// 執行示範
main();
