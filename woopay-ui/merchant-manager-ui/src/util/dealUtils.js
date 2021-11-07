let dealParams =(params)=>{
    //如果参数存在，不存在直接return一个空对象出去
    if(params){
        //遍历参数对象，
        Object.keys(params).forEach((item)=>{
            //判断参数是不是一个字符串，如果是字符串则去掉空格
            if(typeof params[item]=="string"){
                params[item]=params[item].replace(/\s+/g,"");
            }
        });
        return params
    }else{
        return {}
    }
}
export default{
    dealParams
}