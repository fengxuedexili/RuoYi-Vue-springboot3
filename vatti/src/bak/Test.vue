<template>
 
    <div>
      <!-- 跑马灯  -->
      <div>
        <el-carousel :interval="4000" height="750px">
          <el-carousel-item v-for="item in imgList" :key="item.id">
            <img :src="item.idView" class="image">
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>
    <div>
      <el-row>
        <el-col :span="12">
          <img src="@/assets/images/home_4.jpg">
          <div class="home-p-title">
            <span class="zh">抽油烟机</span><br>
            <span class="en">KITCHEN VENTILATOR</span>
          </div>
        </el-col>
        <el-col :span="12">
          <img src="@/assets/images/home_5.jpg">
          <div class="home-p-title">
            <span class="zh">嵌入式灶具</span><br>
            <span class="en">KITCHEN RANGE</span>
          </div>
        </el-col>
      </el-row>
  
      <el-row>
        <el-col :span="12">
          <img src="@/assets/images/home_7.jpg">
          <div class="home-p-title">
            <span class="zh white">嵌入式洗碗机</span><br>
            <span class="en">DISHWASHER</span>
          </div>
        </el-col>
        <el-col :span="12">
          <img src="@/assets/images/home_8.jpg">
          <div class="home-p-title">
            <span class="zh">净水器</span><br>
            <span class="en">WATER HEATER</span>
          </div>
        </el-col>
      </el-row>
  
      <el-row>
        <el-col :span="24">
          <img src="@/assets/images/home_9.jpg">
          <div class="home-p-title" style="bottom: 40%;text-align:left;left: 5%;">
            <span class="zh">最新资讯与活动尽在掌握，全方位服务为您的美味厨房生活保驾护航</span><br>
            <span class="en"> Contain the latest information and activities,a full range of services to escort your
              delicious kitchen life. </span>
          </div>
        </el-col>
  
      </el-row>
    </div>

  </template>
  
  <!-- #####################################################     ################################################################## -->
  <script>
  
  
  export default {
    name: 'index',
  
    data() {
      return {
        imgList: [
          { id: 0, idView: 'http://www.vatti.com.cn//Uploads/picture/655f2163e5102.jpg' },
          { id: 1, idView: 'http://www.vatti.com.cn//Uploads/picture/665d94449cbca.jpg' },
          { id: 2, idView: 'http://www.vatti.com.cn//Uploads/picture/66b1d4c599760.jpg' },
          { id: 3, idView: 'http://www.vatti.com.cn//Uploads/picture/6412748505297.jpg' },
        ],
        
      };
    },
      
  }
  
  
  </script>
  
  <style>
  

  

  
  .image {
    /* 图片自适应 */
    z-index: -1;
    width: 100%;
    height: 100%;
    object-fit: fill;
    /* object-fit: scale-down; */
  }
  
  img {
    z-index: -1;
    width: 100%;
    height: 100%;
    object-fit: contain;
  }
  
  /* ##############################################################   */
  .home-p-title {
    position: absolute;
    bottom: 5%;
    text-align: center;
    width: 50%;
  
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
  
  
  
  
  
  
  
  
  