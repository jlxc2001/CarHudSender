# CarHudSender

车机端 App：用 MediaProjection 截取高德左上角导航卡片，裁切后通过 HTTP POST 发送到红米 3S HUD 接收端。

默认发送地址：`http://红米IP:45678/frame`

第一版建议参数：
- X=150
- Y=45
- W=760
- H=270
- Interval=1000ms
- Quality=70

使用流程：
1. 在红米 3S 端先运行接收器，记下 IP。
2. 车机端打开 Car HUD Sender，填入红米 IP。
3. 点击开始发送，授权屏幕捕获。
4. 切回高德地图开始导航。

