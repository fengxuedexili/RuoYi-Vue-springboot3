

<template>
  <div>
    <el-row>
      <el-col :span="24">
        <a   >
          <img src="@/assets/images/15260379890578bdmmd.jpg">
          <div class="about-p-title" style="bottom: 50%;left: 45%;">
          </div>
        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="12" :offset="6" style="text-align: center;">
        <a   >
          <h1>社会招聘<br>
            面向社会招收复合型人才
          </h1>
          <img src="@/assets/images/re1.jpg">

        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="8" :offset="8" style="text-align: center;margin-top: 50px;margin-bottom: 100px;">
        <a   >
          <h1>校园招聘<br>
            欢迎优秀毕业生前来应聘
          </h1>
          <img src="@/assets/images/re2.png">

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










