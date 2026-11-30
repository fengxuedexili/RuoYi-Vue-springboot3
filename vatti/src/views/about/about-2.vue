<template>
  <div>
    <el-row>
      <el-col :span="24">
        <a  >
          <img src="@/assets/images/15206720682853jtfnw.jpg">
          <div class="about-p-title" style="bottom: 50%;left: 45%;">
            <h1>高端智能厨电</h1>
          </div>
        </a>
      </el-col>

    </el-row>



    <el-row>
      <el-col :span="24">
        <a  >
          <img src="@/assets/picture/sm_p_5.jpg">
          <div class="about-p-title" style="bottom: 30%;text-align:left;left: 5%;">
            <img src="@/assets/picture/gs03.png">
            <h3>2010年至2015年<br>
              从2010成立开始公司进入了一段艰难且痛苦的磨合和成长期，但是这段时间的成长让公司的名望和业绩有了长足的进步。<br>
              在2015年末公司在市场和行业中有了一定的用户和名声，公司为未来五年做了宏观的规划和预期。<br>
              2015年至今<br>
              公司在2015年深入地调研和分析市场后认为，未来五年的规划不仅仅需要考虑预期的市场风向。<br>
              还需要考虑未来大环境的影响，如未来可能出现互联网、物联网、人工智能等技术大规模普及和变革。 <br>
              所以在这几年里，公司投入大量的资本进行产品研发，力保产品紧跟时代脚步。</h3>
          </div>

        </a>
      </el-col>

    </el-row>


    <el-row>
      <el-col :span="24">
        <a  >
          <img src="@/assets/picture/sm_p_6.jpg">
          <div class="about-p-title" style="bottom: 40%;text-align:left;left: 45%;">
            <img src="@/assets/picture/gs04.png">
            <h3>xx省著名商标<br>
              xx省就业先进企业<br>
              xx省政府质量奖<br>
              xx省质量诚信标杆典型企业<br>
              xxxx年度最具核心技术及创新奖
            </h3>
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










