# 觀察者模式最佳實踐指南

## 實現清單

### ✅ 應該做的事

1. **保持觀察者接口簡單**
   ```java
   // ✓ 好的設計
   interface Observer {
       void update(Subject subject);
   }

   // ✗ 避免過度複雜
   interface Observer {
       void update(Subject subject, Event event, Context context, MetaData meta);
   }
   ```

2. **使用拉模型提供靈活性**
   ```python
   # ✓ 拉模型 - 觀察者選擇需要的數據
   class Observer:
       def update(self, subject):
           if self.interested_in_temperature:
               temp = subject.get_temperature()
               # 處理溫度
   ```

3. **在通知前先改變狀態**
   ```javascript
   // ✓ 正確順序
   setState(newState) {
       this.state = newState;      // 先改變狀態
       this.notifyObservers();     // 再通知
   }

   // ✗ 錯誤順序
   setState(newState) {
       this.notifyObservers();     // 觀察者會獲取舊狀態!
       this.state = newState;
   }
   ```

4. **處理觀察者異常**
   ```java
   // ✓ 異常處理
   public void notifyObservers() {
       for (Observer observer : observers) {
           try {
               observer.update(this);
           } catch (Exception e) {
               logger.error("Observer update failed", e);
               // 繼續通知其他觀察者
           }
       }
   }
   ```

5. **避免在更新中修改主題**
   ```python
   # ✗ 危險: 在 update 中改變主題狀態
   class BadObserver:
       def update(self, subject):
           subject.set_state(new_state)  # 可能造成無限循環!

   # ✓ 使用標誌延遲處理
   class GoodObserver:
       def update(self, subject):
           self.pending_changes.append(new_state)
           # 在 update 完成後再處理
   ```

6. **提供註冊/取消註冊的便捷方法**
   ```typescript
   class Subject {
       // ✓ 提供 with 方法模式
       withObserver(observer: Observer): this {
           this.attach(observer);
           return this;
       }

       // 使用
       subject
           .withObserver(observer1)
           .withObserver(observer2)
           .withObserver(observer3);
   }
   ```

### ❌ 應該避免的事

1. **不要創建循環依賴**
   ```
   ✗ 錯誤:
   Subject A → Observer B (也是 Subject) → Observer C (觀察 A)
       ↑_______________________________________________|
                        循環!
   ```

2. **不要在析構函數中通知**
   ```cpp
   // ✗ 危險
   class Subject {
       ~Subject() {
           notifyObservers();  // 對象已在銷毀中!
       }
   }
   ```

3. **不要假設通知順序**
   ```python
   # ✗ 不可靠
   # Observer1 必須在 Observer2 之前執行

   # ✓ 如果需要順序,使用優先級
   class PrioritySubject:
       def attach(self, observer, priority=0):
           self.observers.append((priority, observer))
           self.observers.sort(key=lambda x: x[0], reverse=True)
   ```

4. **不要忘記取消註冊**
   ```javascript
   // ✗ 內存洩漏
   class Component {
       constructor() {
           eventBus.attach(this);
           // 忘記在 destroy 時 detach
       }
   }

   // ✓ 正確清理
   class Component {
       constructor() {
           eventBus.attach(this);
       }

       destroy() {
           eventBus.detach(this);  // 記得清理
       }
   }
   ```

---

## 性能優化技巧

### 1. 批量更新

```python
class OptimizedSubject:
    def __init__(self):
        self.observers = []
        self.batch_mode = False
        self.pending_notification = False

    def begin_batch(self):
        """開始批量更新"""
        self.batch_mode = True
        self.pending_notification = False

    def end_batch(self):
        """結束批量更新並通知"""
        self.batch_mode = False
        if self.pending_notification:
            self.notify()
            self.pending_notification = False

    def set_state(self, state):
        self.state = state
        if self.batch_mode:
            self.pending_notification = True
        else:
            self.notify()

# 使用
subject.begin_batch()
subject.set_state(state1)
subject.set_state(state2)
subject.set_state(state3)
subject.end_batch()  # 只通知一次
```

### 2. 延遲通知

```javascript
class LazyNotificationSubject {
    constructor() {
        this.observers = [];
        this.notificationTimer = null;
        this.notificationDelay = 100; // 100ms
    }

    setState(newState) {
        this.state = newState;

        // 取消之前的計時器
        if (this.notificationTimer) {
            clearTimeout(this.notificationTimer);
        }

        // 設置新的延遲通知
        this.notificationTimer = setTimeout(() => {
            this.notify();
            this.notificationTimer = null;
        }, this.notificationDelay);
    }
}
```

### 3. 條件通知

```java
public class ConditionalSubject extends Subject {
    private boolean significantChange(State oldState, State newState) {
        // 只有變化超過閾值才通知
        return Math.abs(newState.value - oldState.value) > threshold;
    }

    @Override
    public void setState(State newState) {
        State oldState = this.state;
        this.state = newState;

        if (significantChange(oldState, newState)) {
            notifyObservers();
        }
    }
}
```

### 4. 選擇性通知

```python
class SelectiveSubject:
    def __init__(self):
        self.observers = {}  # {event_type: [observers]}

    def attach(self, observer, event_types):
        """註冊觀察者並指定感興趣的事件類型"""
        for event_type in event_types:
            if event_type not in self.observers:
                self.observers[event_type] = []
            self.observers[event_type].append(observer)

    def notify(self, event_type):
        """只通知對該事件感興趣的觀察者"""
        if event_type in self.observers:
            for observer in self.observers[event_type]:
                observer.update(self, event_type)

# 使用
subject.attach(temp_observer, ['temperature'])
subject.attach(humidity_observer, ['humidity'])
subject.attach(all_observer, ['temperature', 'humidity', 'pressure'])
```

---

## 常見陷阱與解決方案

### 陷阱 1: 內存洩漏

**問題:**
```javascript
// Subject 持有 Observer 的強引用
// 即使 Observer 不再使用,也無法被垃圾回收
class Subject {
    constructor() {
        this.observers = [];  // 強引用
    }
}
```

**解決方案:**
```javascript
// 使用 WeakSet (如果不需要迭代)
class Subject {
    constructor() {
        this.observers = new WeakSet();
    }

    attach(observer) {
        this.observers.add(observer);
    }

    notify() {
        // 注意: WeakSet 不可迭代
        // 需要其他策略
    }
}

// 或者提供自動清理機制
class Subject {
    constructor() {
        this.observers = new Map();  // observer -> metadata
    }

    attach(observer, options = {}) {
        this.observers.set(observer, {
            autoDetach: options.autoDetach,
            createdAt: Date.now()
        });
    }

    cleanupStaleObservers() {
        const now = Date.now();
        for (let [observer, meta] of this.observers) {
            if (meta.autoDetach && (now - meta.createdAt) > meta.autoDetach) {
                this.observers.delete(observer);
            }
        }
    }
}
```

### 陷阱 2: 更新風暴

**問題:**
```python
# 一個改變觸發大量更新
subject.temperature = 25  # 通知所有觀察者
subject.humidity = 60     # 通知所有觀察者
subject.pressure = 1013   # 通知所有觀察者
# 結果: 3 次完整通知循環!
```

**解決方案:**
```python
class BatchUpdateSubject:
    def __init__(self):
        self.observers = []
        self._update_lock = False

    @contextmanager
    def batch_update(self):
        """批量更新上下文管理器"""
        self._update_lock = True
        try:
            yield self
        finally:
            self._update_lock = False
            self.notify()

    def notify(self):
        if not self._update_lock:
            for observer in self.observers:
                observer.update(self)

# 使用
with subject.batch_update():
    subject.temperature = 25
    subject.humidity = 60
    subject.pressure = 1013
# 只通知一次!
```

### 陷阱 3: 通知期間修改觀察者列表

**問題:**
```java
// 在通知過程中,某個觀察者取消註冊
public void notifyObservers() {
    for (Observer obs : observers) {  // ConcurrentModificationException!
        obs.update(this);
        // update 中調用了 detach()
    }
}
```

**解決方案:**
```java
public void notifyObservers() {
    // 方案 1: 複製列表
    List<Observer> observersCopy = new ArrayList<>(observers);
    for (Observer obs : observersCopy) {
        obs.update(this);
    }

    // 方案 2: 使用 CopyOnWriteArrayList
    // private final CopyOnWriteArrayList<Observer> observers;

    // 方案 3: 使用迭代器
    Iterator<Observer> it = observers.iterator();
    while (it.hasNext()) {
        Observer obs = it.next();
        try {
            obs.update(this);
        } catch (Exception e) {
            it.remove();  // 安全移除
        }
    }
}
```

### 陷阱 4: 同步問題

**問題:**
```python
# 多線程環境下的競態條件
class UnsafeSubject:
    def notify(self):
        for observer in self.observers:  # 可能同時被修改
            observer.update(self)
```

**解決方案:**
```python
import threading

class ThreadSafeSubject:
    def __init__(self):
        self.observers = []
        self.lock = threading.RLock()

    def attach(self, observer):
        with self.lock:
            if observer not in self.observers:
                self.observers.append(observer)

    def detach(self, observer):
        with self.lock:
            if observer in self.observers:
                self.observers.remove(observer)

    def notify(self):
        with self.lock:
            observers_copy = self.observers.copy()

        # 在鎖外通知,避免死鎖
        for observer in observers_copy:
            observer.update(self)
```

---

## 測試策略

### 1. 單元測試模板

```python
import unittest
from unittest.mock import Mock, call

class TestObserverPattern(unittest.TestCase):
    def setUp(self):
        self.subject = ConcreteSubject()
        self.observer1 = Mock(spec=Observer)
        self.observer2 = Mock(spec=Observer)

    def test_attach_observer(self):
        """測試註冊觀察者"""
        self.subject.attach(self.observer1)
        self.assertIn(self.observer1, self.subject._observers)

    def test_detach_observer(self):
        """測試移除觀察者"""
        self.subject.attach(self.observer1)
        self.subject.detach(self.observer1)
        self.assertNotIn(self.observer1, self.subject._observers)

    def test_notify_all_observers(self):
        """測試通知所有觀察者"""
        self.subject.attach(self.observer1)
        self.subject.attach(self.observer2)

        self.subject.set_state("new_state")

        self.observer1.update.assert_called_once_with(self.subject)
        self.observer2.update.assert_called_once_with(self.subject)

    def test_state_change_triggers_notification(self):
        """測試狀態改變觸發通知"""
        self.subject.attach(self.observer1)

        self.subject.set_state("state1")
        self.subject.set_state("state2")

        self.assertEqual(self.observer1.update.call_count, 2)

    def test_observer_exception_does_not_affect_others(self):
        """測試觀察者異常不影響其他觀察者"""
        self.observer1.update.side_effect = Exception("Observer1 failed")

        self.subject.attach(self.observer1)
        self.subject.attach(self.observer2)

        self.subject.set_state("new_state")

        # observer2 仍然被通知
        self.observer2.update.assert_called_once()
```

### 2. 整合測試

```javascript
describe('Weather Station Integration Test', () => {
    let weatherStation;
    let displays;

    beforeEach(() => {
        weatherStation = new WeatherStation();
        displays = [
            new CurrentConditionsDisplay(),
            new StatisticsDisplay(),
            new ForecastDisplay()
        ];

        displays.forEach(display => {
            weatherStation.attach(display);
        });
    });

    test('all displays update when weather changes', () => {
        weatherStation.setMeasurements(25, 65, 1013);

        displays.forEach(display => {
            expect(display.isUpdated()).toBe(true);
            expect(display.getLastUpdate()).toEqual({
                temperature: 25,
                humidity: 65,
                pressure: 1013
            });
        });
    });

    test('display statistics accumulate over multiple updates', () => {
        const stats = displays[1]; // StatisticsDisplay

        weatherStation.setMeasurements(20, 60, 1010);
        weatherStation.setMeasurements(25, 65, 1013);
        weatherStation.setMeasurements(22, 62, 1011);

        expect(stats.getAverageTemperature()).toBeCloseTo(22.33, 2);
        expect(stats.getMaxTemperature()).toBe(25);
        expect(stats.getMinTemperature()).toBe(20);
    });
});
```

---

## 實際應用案例研究

### 案例 1: GUI 事件系統

```typescript
// 按鈕點擊事件的觀察者模式
class Button implements Subject {
    private listeners: Set<EventListener> = new Set();

    onClick(listener: EventListener): void {
        this.listeners.add(listener);
    }

    offClick(listener: EventListener): void {
        this.listeners.delete(listener);
    }

    private notifyClick(event: MouseEvent): void {
        this.listeners.forEach(listener => {
            listener.handleEvent(event);
        });
    }
}

// 使用
const saveButton = new Button();

saveButton.onClick((event) => {
    console.log('Saving data...');
    saveData();
});

saveButton.onClick((event) => {
    console.log('Logging action...');
    logAction('save');
});

saveButton.onClick((event) => {
    console.log('Showing notification...');
    showNotification('Saved!');
});
```

### 案例 2: 狀態管理 (類似 Redux)

```javascript
class Store {
    constructor(reducer, initialState) {
        this.reducer = reducer;
        this.state = initialState;
        this.listeners = [];
    }

    subscribe(listener) {
        this.listeners.push(listener);

        // 返回取消訂閱函數
        return () => {
            const index = this.listeners.indexOf(listener);
            if (index > -1) {
                this.listeners.splice(index, 1);
            }
        };
    }

    dispatch(action) {
        this.state = this.reducer(this.state, action);
        this.listeners.forEach(listener => listener(this.state));
    }

    getState() {
        return this.state;
    }
}

// 使用
const store = new Store(rootReducer, initialState);

const unsubscribe = store.subscribe((state) => {
    console.log('State changed:', state);
    updateUI(state);
});

store.dispatch({ type: 'INCREMENT' });
store.dispatch({ type: 'DECREMENT' });

// 清理
unsubscribe();
```

### 案例 3: 數據綁定 (MVVM)

```python
class ObservableProperty:
    """可觀察的屬性"""

    def __init__(self, initial_value=None):
        self._value = initial_value
        self._observers = []

    def bind(self, callback):
        """綁定觀察者"""
        self._observers.append(callback)

    def get(self):
        return self._value

    def set(self, value):
        if self._value != value:
            old_value = self._value
            self._value = value
            self._notify(old_value, value)

    def _notify(self, old_value, new_value):
        for observer in self._observers:
            observer(old_value, new_value)

class ViewModel:
    def __init__(self):
        self.username = ObservableProperty("")
        self.email = ObservableProperty("")

    def validate(self):
        # 驗證邏輯
        pass

# View (UI 組件)
class LoginView:
    def __init__(self, view_model):
        self.view_model = view_model

        # 綁定視圖到 ViewModel
        self.view_model.username.bind(self.on_username_changed)
        self.view_model.email.bind(self.on_email_changed)

    def on_username_changed(self, old, new):
        print(f"Username changed: {old} -> {new}")
        self.update_username_field(new)

    def on_email_changed(self, old, new):
        print(f"Email changed: {old} -> {new}")
        self.update_email_field(new)

# 使用
vm = ViewModel()
view = LoginView(vm)

vm.username.set("john_doe")  # 自動更新 UI
vm.email.set("john@example.com")  # 自動更新 UI
```

---

## 檢查清單

在實現觀察者模式之前,檢查以下項目:

- [ ] 確定了清晰的主題(Subject)和觀察者(Observer)角色
- [ ] 定義了簡潔的觀察者接口
- [ ] 決定使用推模型還是拉模型
- [ ] 考慮了線程安全問題
- [ ] 實現了異常處理機制
- [ ] 提供了註冊和取消註冊的方法
- [ ] 避免了內存洩漏(考慮使用弱引用)
- [ ] 處理了通知期間修改觀察者列表的情況
- [ ] 考慮了性能優化(批量更新、延遲通知等)
- [ ] 編寫了相應的單元測試
- [ ] 記錄了使用文檔和示例

---

## 參考資源

- **設計模式: 可複用物件導向軟體的基礎** - GoF
- **Head First 設計模式** - Freeman & Freeman
- **Java 設計模式** - Vaskaran Sarcar
- **重構: 改善既有程式的設計** - Martin Fowler

---

## 總結

觀察者模式是一個強大而靈活的設計模式,但需要謹慎實現。遵循本指南中的最佳實踐,可以避免常見的陷阱,構建出健壯、高效、易維護的觀察者模式實現。

記住核心原則:
- **保持簡單**: 不要過度設計
- **注意性能**: 考慮通知開銷
- **處理異常**: 保護系統穩定性
- **及時清理**: 避免內存洩漏
- **充分測試**: 確保正確性
