package com.nedal.vrcinema

import android.opengl.GLES20

object ShaderUtils {
    fun compile(type: Int, source: String): Int { val id = GLES20.glCreateShader(type); GLES20.glShaderSource(id, source); GLES20.glCompileShader(id); val ok = IntArray(1); GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, ok, 0); if (ok[0] == 0) { val log = GLES20.glGetShaderInfoLog(id); GLES20.glDeleteShader(id); error("Shader compile failed: $log") }; return id }
    fun link(vertex: String, fragment: String): Int { val p = GLES20.glCreateProgram(); GLES20.glAttachShader(p, compile(GLES20.GL_VERTEX_SHADER, vertex)); GLES20.glAttachShader(p, compile(GLES20.GL_FRAGMENT_SHADER, fragment)); GLES20.glLinkProgram(p); val ok = IntArray(1); GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, ok, 0); if (ok[0] == 0) error("Program link failed: ${GLES20.glGetProgramInfoLog(p)}"); return p }
    const val VERTEX = "attribute vec4 aPosition; attribute vec2 aTexCoord; varying vec2 vTexCoord; void main(){ gl_Position=aPosition; vTexCoord=aTexCoord; }"
    const val FRAGMENT = "precision mediump float; uniform samplerExternalOES uTexture; uniform float k1; uniform float k2; uniform float scale; uniform float shift; uniform int layoutMode; varying vec2 vTexCoord; #extension GL_OES_EGL_image_external : require void main(){ vec2 p=vTexCoord*2.0-1.0; float eye=p.x<0.0?0.0:1.0; vec2 q=vec2(p.x*2.0-eye*2.0+1.0,p.y); float r2=dot(q,q); q*=1.0+k1*r2+k2*r2*r2; q/=scale; if(abs(q.x)>1.0||abs(q.y)>1.0){gl_FragColor=vec4(0.0);return;} vec2 uv=vec2((q.x+1.0)*0.5,(q.y+1.0)*0.5); if(layoutMode==1) uv.x=(uv.x+eye)*0.5; else if(layoutMode==2) uv.y=(uv.y+(eye<0.5?0.0:0.5))*0.5; gl_FragColor=texture2D(uTexture,uv); }"
}
