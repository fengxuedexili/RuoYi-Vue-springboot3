<template>
  <div>
    <el-row>
      <el-col :span="24">
        <a >
          <img src="@/assets/images/15206720682853jtfnw.jpg">
          <div class="about-p-title" style="bottom: 50%;left: 45%;">
            <h1>高端智能厨电</h1>
          </div>
        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="24">
        <a >
          <img src="@/assets/picture/sm_p_2.jpg">
          <div class="about-p-title" style="bottom: 40%;text-align:left;left: 60%;">
            <img src="@/assets/picture/gs01.png">
            <h3>多一点智慧，就有更多的爱去经营一个幸福的家。我们深信，人们选择一件厨电产品的原动力，永远都是她们对家人的爱。真正的高端智能科技，不会是冰冷的程序，而是将家务工序繁琐简化，让人们有更多时间与家人分享爱的时光。
            </h3>
          </div>
        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="24">
        <a >
          <img src="@/assets/picture/sm_p_3.jpg">
          <div class="about-p-title" style="bottom: 30%;text-align:left;left: 5%;">
            <img src="@/assets/picture/gs02.png">
            <h4 >本公司从创立至今，专注于厨电领域，始终以产品创新为企业战略重心。<br>
              拥有优质的产品供应链、专业的研发团队，助力公司成为屹立世界的中国品牌。<br>
              产品涵盖灶具、抽油烟机、热水器、洗碗机、蒸箱、烤箱、消毒柜、橱柜、净水器、后厨房电器等多款产品。</h4>
          </div>

        </a>
      </el-col>

    </el-row>
  </div>
</template>

<!-- #####################################################     ################################################################## -->
<script>


export default {
  name: 'index',

}


</script>

<style>
img {
  z-index: -1;
  width: 100%;
  height: 100%;
  object-fit: contain;
}

/* ##############################################################   */
.about-p-title {
  position: absolute;
  bottom: 50%;
  text-align: center;
  transition: all 0.3s ease;
  cursor: pointer;
}

.about-p-title:hover {
  transform: scale(1.05);
}


.zh {
  display: block;
  color: #000;
  font-size: x-large;
}

.en {
  display: block;
  color: #bf9d5a;
  font-weight: bold;
  margin-top: -10px;
}
</style>










