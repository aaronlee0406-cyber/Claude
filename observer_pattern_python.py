"""
觀察者模式 - Python 實現
Observer Pattern Implementation in Python
"""

from abc import ABC, abstractmethod
from typing import List


# 觀察者接口
class Observer(ABC):
    """觀察者抽象類"""

    @abstractmethod
    def update(self, subject) -> None:
        """當主題狀態改變時被調用"""
        pass


# 主題接口
class Subject(ABC):
    """主題抽象類"""

    @abstractmethod
    def attach(self, observer: Observer) -> None:
        """註冊觀察者"""
        pass

    @abstractmethod
    def detach(self, observer: Observer) -> None:
        """移除觀察者"""
        pass

    @abstractmethod
    def notify(self) -> None:
        """通知所有觀察者"""
        pass


# 具體主題：氣象站
class WeatherStation(Subject):
    """氣象站 - 具體主題"""

    def __init__(self):
        self._observers: List[Observer] = []
        self._temperature: float = 0.0
        self._humidity: float = 0.0
        self._pressure: float = 0.0

    def attach(self, observer: Observer) -> None:
        """註冊觀察者"""
        if observer not in self._observers:
            self._observers.append(observer)
            print(f"✓ 已註冊觀察者: {observer.__class__.__name__}")

    def detach(self, observer: Observer) -> None:
        """移除觀察者"""
        if observer in self._observers:
            self._observers.remove(observer)
            print(f"✗ 已移除觀察者: {observer.__class__.__name__}")

    def notify(self) -> None:
        """通知所有觀察者"""
        print("\n📢 氣象站正在通知所有觀察者...")
        for observer in self._observers:
            observer.update(self)

    def set_measurements(self, temperature: float, humidity: float, pressure: float) -> None:
        """設置氣象數據"""
        print(f"\n🌡️  氣象站數據更新:")
        print(f"   溫度: {temperature}°C")
        print(f"   濕度: {humidity}%")
        print(f"   氣壓: {pressure} hPa")

        self._temperature = temperature
        self._humidity = humidity
        self._pressure = pressure
        self.notify()

    @property
    def temperature(self) -> float:
        return self._temperature

    @property
    def humidity(self) -> float:
        return self._humidity

    @property
    def pressure(self) -> float:
        return self._pressure


# 具體觀察者：手機顯示
class PhoneDisplay(Observer):
    """手機顯示 - 具體觀察者"""

    def __init__(self, name: str):
        self.name = name

    def update(self, subject: WeatherStation) -> None:
        """更新顯示"""
        print(f"📱 [{self.name}] 收到更新:")
        print(f"   當前溫度: {subject.temperature}°C")
        print(f"   當前濕度: {subject.humidity}%")


# 具體觀察者：電腦顯示
class ComputerDisplay(Observer):
    """電腦顯示 - 具體觀察者"""

    def update(self, subject: WeatherStation) -> None:
        """更新顯示"""
        print(f"💻 [電腦] 收到更新:")
        print(f"   溫度: {subject.temperature}°C")
        print(f"   濕度: {subject.humidity}%")
        print(f"   氣壓: {subject.pressure} hPa")

        # 計算熱指數
        heat_index = subject.temperature + (subject.humidity / 10)
        print(f"   熱指數: {heat_index:.1f}")


# 具體觀察者：統計顯示
class StatisticsDisplay(Observer):
    """統計顯示 - 具體觀察者"""

    def __init__(self):
        self.temperature_history: List[float] = []

    def update(self, subject: WeatherStation) -> None:
        """更新統計"""
        self.temperature_history.append(subject.temperature)
        avg_temp = sum(self.temperature_history) / len(self.temperature_history)
        max_temp = max(self.temperature_history)
        min_temp = min(self.temperature_history)

        print(f"📊 [統計] 收到更新:")
        print(f"   平均溫度: {avg_temp:.1f}°C")
        print(f"   最高溫度: {max_temp}°C")
        print(f"   最低溫度: {min_temp}°C")


# 具體觀察者：預警系統
class AlertSystem(Observer):
    """預警系統 - 具體觀察者"""

    def update(self, subject: WeatherStation) -> None:
        """檢查並發出警報"""
        alerts = []

        if subject.temperature > 35:
            alerts.append("⚠️  高溫警報！")
        elif subject.temperature < 0:
            alerts.append("⚠️  低溫警報！")

        if subject.humidity > 80:
            alerts.append("⚠️  高濕度警報！")

        if alerts:
            print(f"🚨 [預警系統] 收到更新:")
            for alert in alerts:
                print(f"   {alert}")
        else:
            print(f"✅ [預警系統] 天氣狀況正常")


# 示範程式
def main():
    print("=" * 60)
    print("觀察者模式示範 - 氣象站系統")
    print("=" * 60)

    # 創建氣象站（主題）
    weather_station = WeatherStation()

    # 創建觀察者
    phone = PhoneDisplay("小明的手機")
    computer = ComputerDisplay()
    statistics = StatisticsDisplay()
    alert_system = AlertSystem()

    # 註冊觀察者
    print("\n--- 階段 1: 註冊觀察者 ---")
    weather_station.attach(phone)
    weather_station.attach(computer)
    weather_station.attach(statistics)
    weather_station.attach(alert_system)

    # 第一次更新
    print("\n" + "=" * 60)
    print("--- 階段 2: 第一次數據更新 ---")
    weather_station.set_measurements(25.5, 65, 1013.2)

    # 第二次更新
    print("\n" + "=" * 60)
    print("--- 階段 3: 第二次數據更新（高溫） ---")
    weather_station.set_measurements(36.0, 85, 1010.5)

    # 移除一個觀察者
    print("\n" + "=" * 60)
    print("--- 階段 4: 移除手機觀察者 ---")
    weather_station.detach(phone)

    # 第三次更新
    print("\n" + "=" * 60)
    print("--- 階段 5: 第三次數據更新 ---")
    weather_station.set_measurements(22.0, 55, 1015.0)

    print("\n" + "=" * 60)
    print("示範完成！")
    print("=" * 60)


if __name__ == "__main__":
    main()
