package com.blockscepter.api;

// TNT 爆炸威力接口（duck typing API）。
// 由 com.blockscepter.mixin.TntPowerFix mixin 在运行时实现到 PrimedTnt 上，
// 模组代码直接强转即可：
//   ((TntPowerHolder) tnt).setPower(8);
// 注意：接口必须位于 mixin 保留包（com.blockscepter.mixin.*）之外，
// 否则会触发 IllegalClassLoadError。
// 威力会写入自定义 NBT 标签 "power"，随实体存档保存。
public interface TntPowerHolder {
    int getPower();

    void setPower(int power);
}
