package com.jiangquan.reggie.filter;

import com.alibaba.fastjson.JSON;
import com.jiangquan.reggie.common.BaseContext;
import com.jiangquan.reggie.common.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 检查用户是否已经登录
 */
@WebFilter(filterName = "loginCheckFilter",urlPatterns = "/*")
@Slf4j
public class LoginCheckFilter implements Filter {
    //路径匹配器，支持通配符
    public static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        HttpServletResponse response = (HttpServletResponse)servletResponse;

        //1.获取本次请求的URI
        String requestURI = request.getRequestURI();
        log.info("拦截到请求：{}",requestURI);
        //定义不需要过滤的路径
        String[] urls = new String[]{
                "/employee/login",
                "/employee/logout",
                "/backend/**",
                "/front/**",
                "/common/**",
                "/user/sendMsg",
                "/user/login"
        };

        //2.判断本次请求是否需要处理
        boolean check = check(urls, requestURI);

        //3.如果不需要处理，直接放行
        if(check){
            filterChain.doFilter(request,response);//放行
            return;
        }
        //4-1.if不成立   则判断登录状态，如果已经登录 则直接放行
        if(request.getSession().getAttribute("employee")!=null){ //能从session取出东西，表示已经登录
            //获取当前用户id
            Long empId = (Long) request.getSession().getAttribute("employee");
            BaseContext.setCurrentId(empId); //存入当前线程当中
            filterChain.doFilter(request,response);//放行
            return;
        }

        //4-2.if不成立   则判断登录状态，如果已经登录 则直接放行
        if(request.getSession().getAttribute("user")!=null){ //能从session取出东西，表示已经登录
            //获取当前用户id
            Long userId = (Long) request.getSession().getAttribute("user");
            BaseContext.setCurrentId(userId); //存入当前线程当中
            filterChain.doFilter(request,response);//放行
            return;
        }

        //5.如果未登录则返回未登录结果，通过输出流方式向客户端页面响应数据
        //前端页面里面写了if (res.data.code === 0 && res.data.msg === 'NOTLOGIN') {  // 返回登录页面
        response.getWriter().write(JSON.toJSONString(R.error("NOTLOGIN")));
        return;




    }

    /**
     * 路径匹配 检查本次请求是否需要放行
     * @param urls
     * @param requestIRI
     * @return
     */
    public boolean check(String[] urls,String requestIRI){
        for(String url : urls){
            boolean match = PATH_MATCHER.match(url, requestIRI);
            if(match){
                return true; //匹配上了
            }
        }
        return false;//没匹配上
    }
}
