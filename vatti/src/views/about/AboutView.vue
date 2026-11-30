<template>
  <div>
    <el-row>
      <el-col :span="24">
        <a href="/about">
          <img src="@/assets/picture/join-banner.jpg">
          <div class="about-p-title" style="bottom: 40%;text-align:left;left: 5%;">
            <h1>JOIN US<br>
              加入我们，感受智慧，创造不凡</h1>
          </div>
        </a>
      </el-col>

    </el-row>

    <el-row>
      <el-col :span="12">
        <a href="/about-1">
          <img src="@/assets/images/join-nav-social.jpg">
          <div class="about-p-title">
            <span class="zh white">公司简介</span><br>
            <span class="en">Company Profile</span>
          </div>
        </a>
      </el-col>
      <el-col :span="12">
        <a href="/about-2">
          <img src="@/assets/images/join-nav-campus.jpg">
          <div class="about-p-title">
            <span class="zh">发展历程</span><br>
            <span class="en">Development Path</span>
          </div>
        </a>
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="12">
        <a href="/about-3">
          <img src="@/assets/images/join-nav-employment.jpg">
          <div class="about-p-title">
            <span class="zh white">公司招聘</span><br>
            <span class="en">Company Recruitment</span>
          </div>
        </a>
      </el-col>
      <el-col :span="12">
        <a href="/about-4">
          <img src="@/assets/images/join-nav-culture.jpg">
          <div class="about-p-title">
            <span class="zh">公司合作</span><br>
            <span class="en">Business Cooperation</span>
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
  width: 50%;
  transition: all 0.3s ease;
  cursor: pointer;

}

.about-p-title:hover {
  transform: scale(1.05);
}

.about-p-title:hover .zh {
  color: #bf9d5a;
}

.about-p-title:hover .en {
  color: #000;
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










