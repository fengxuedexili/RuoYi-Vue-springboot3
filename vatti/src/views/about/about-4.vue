

<template>
  <div>
    <el-row>
      <el-col :span="24">
        <a>
          <img src="@/assets/images/15206720682853jtfnw.jpg">
          <div class="about-p-title" style="bottom: 50%;left: 45%;">
            <h1>高端智能厨电</h1>
          </div>
        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="12" :offset="6" style="text-align: center;">
        <a>
          <h1>加盟条件</h1>
          <h3>
            作为中国厨房电器行业的领导者，一直秉持发展共赢的客户之道，我们始终欢迎广大客户的合作需求，<br>
            我们更希望和众多的优秀加盟商一起，打造更快乐的烹饪、更温馨的厨房、更美好的生活。
          </h3>
          <img src="@/assets/images/coo1.png">

        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="12" :offset="6" style="text-align: center;margin-top: 50px;margin-bottom: 100px;">
        <a>
          <h1>加盟流程</h1>
          <h3>
            本公司在与众多房地产企业合作的同时，通过不断挖掘客户需求并进行自我完善和提升
          </h3>
          <img src="@/assets/images/coo2.png">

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










