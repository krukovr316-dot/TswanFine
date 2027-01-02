// Deterministic sources for the TswanFine v2.0 chat backgrounds.
// Run from the repository root with Node.js and @napi-rs/canvas 0.1.80.
// The renderer works offline, one 1080 x 1920 image at a time.
'use strict'
const fs = require('node:fs')
const { createCanvas } = require('@napi-rs/canvas')
const out = 'TMessagesProj/src/main/res-finegram/drawable-nodpi/tswan_wall_'
const {abs, atan2, cos, exp, floor, hypot, max, min, pow, sin, sqrt} = Math
const aspect = 16/9
let seed = 12027
const rand = () => (seed = (Math.imul(seed,1664525) + 1013904223) >>> 0) / 4294967296
const noiseTable = Float32Array.from({length: 256*256}, () => rand() * 2 - 1)
const clamp = t => max(0, min(1, t))
const ease = t => t * t * (3 - 2*t)
const step = (a,b,t) => ease(clamp((t-a)/(b-a)))
const lerp = (a,b,t) => a+(b-a)*t
const mix = (a,b,t) => [lerp(a[0],b[0],t),lerp(a[1],b[1],t),lerp(a[2],b[2],t)]
function light(c, tint, energy) {
    c[0] += tint[0]*energy
    c[1] += tint[1]*energy
    c[2] += tint[2]*energy
    return c
}
const white = [255,254,248], ice = [128,211,255], amber = [255,160,50]
const bell = (d,width) => exp(-((d/width)**2))
const spot = (x,y,w,h=w) => exp(-((x/w)**2+(y/h)**2))
function sample(x,y) {
    const ix=floor(x), iy=floor(y), u=ease(x-ix), v=ease(y-iy)
    const a=ix & 255, b=(ix+1)&255, j=(iy&255)<<8, k=((iy+1)&255)<<8
    return lerp(lerp(noiseTable[j+a],noiseTable[j+b],u),
                lerp(noiseTable[k+a],noiseTable[k+b],u),v)
}
function cloud(x,y,octaves=6) {
    let a=0, amplitude=.54
    for (let i=0; i<octaves; i++) {
        a += sample(x,y)*amplitude
        const nx = 1.67*x-1.21*y+9.84
        y = 1.21*x+1.67*y+5.23
        x = nx
        amplitude *= .52
    }
    return a
}

// A stack of thick, transparent optical lenses. Each edge has a shaded inner wall,
// a narrow spectral reflection and a broad displaced caustic on the layer below.
function liquid(x,y) {
    const c=[5,14,39]
    light(c,[0,160,185],spot(x-.12,y-.2,.65,.31))
    light(c,[106,36,178],spot(x-.78,y-.67,.52,.45))
    light(c,[6,85,171],spot(x-.25,y-.9,.43,.28))
    const u=x+.19*sin(y*5.9-.3), v=y*aspect+.10*cos(x*3.1)
    for (let i=0;i<3;i++) {
        const a=u-[.83,-.06,.86][i], b=v-[.13,1.64,1.51][i]
        const d=hypot(a,b)-[.685,.815,.58][i], t=atan2(b,a)+i*2.7
        const gloss=pow(.5+.5*cos(t*5+.65),3)
        const surface=step(.001,-.001,d)
        const tint=mix([38,233,238],[195,118,255],.5+.5*cos(t*4-.61))
        const l=bell(d+.034,.055)*(.12+gloss*.43)+bell(d+.145,.135)*.22
        const shade=surface*(.18+.48*bell(d+.073,.081))+.17*bell(d-.025,.033)
        for(let k=0;k<3;k++) c[k] *= 1-shade
        light(c,tint,l*surface+.19*bell(d-.019,.028)*gloss)
        light(c,tint,bell(d+.005,.006)*(.42+.7*gloss))
        light(c,white,bell(d,.00145)*(.57+.9*gloss)+.43*gloss*bell(d+.017,.003))
    }
    return c
}

function auroraSilk(x,y) {
    const t=x+.24*sin(y*6.4+.25)+.12*sin(y*10.4-2.1)+.52*y
    const u=t+.045*cos(x*4+y*4)
    const c=[6,17,40]
    const tint=mix([10,237,196],[153,61,243],step(.49,1.30,u+.3*y))
    light(c,tint, (.20+.13*cos(u*12))*(.74+.26*sin(y*5)))
    for(let i=0;i<5;i++){
        const d=u-.06-i*.35+.052*sin(y*6+i*.88)
        const fold=bell(d+.057,.086)*step(.015,-.15,d)-.12*bell(d-.05,.075)
        const spec=bell(d+.063,.03)*.16+bell(d-.025,.13)*.24
        const lobe=.28+.73*pow(.5+.5*sin(5*y+i*2.8),2)
        light(c,tint,(fold*.86+spec)*lobe)
        light(c,[101,219,251],lobe*(.20*bell(d+.08,.042)+.25*bell(d+.089,.012)))
    }
    return c
}

function velvet(x,y) {
    const c=[4,5,10]
    const d=y*aspect-(1.26-.84*x+.38*sin(4.3*x+.67))
    const v=y*aspect-(.33+.52*x-.35*sin(3.9*x+.1))
    for (const [q,k] of [[d,x],[v,1-x]]) {
        const t=q + .049*sin(q*9+2*k)
        const a = step(-.04,.10,t)*bell(t-.15,.19)*(.26+.74*bell(k-.54,.32))
        light(c,[61,72,93],a)
        light(c,[108,108,116],bell(t-.053,.045)*.33+bell(t+.24,.08)*.14)
        light(c,[229,185,158],bell(t,.003)*.44*bell(k-.64,.19))
        light(c,[125,86,75],bell(t,.051)*.34*bell(k-.64,.19))
    }
    return c
}

function rubyMist(x,y) {
    const u=1.42*x-.58*y, v=2.1*y+.48*x
    const r=cloud(u*2.5,v*1.7)
    const f=cloud(u*3.1+r,v*2.9+.68*r)
    const g=cloud(u*2.9+f,v*3.4+r-.46*f)
    const t=abs(g+.62*f+.37*sin(5.1*u-1.95*v))
    const l=clamp(.24+r*.7+.62*spot(x-.82,y-.33,.57,.45)+.61*spot(x-.08,y-.75,.49,.25))
    const c=[18,1,13]
    light(c,[158,6,43],l*(.62+f*.42+.54*bell(t,.29)))
    light(c,[199,46,87],l*l*(bell(t,.095)*.42+bell(t,.38)*.36))
    light(c,[254,127,137],pow(l,4)*bell(t,.14)*.48)
    light(c,[81,5,88],spot(x-.24,y-.39,.36,.33)*(.52+.28*g))
    return c
}

function northernGlow(x,y) {
    const sea=.677
    const ref=y>sea
    const y0=ref ? 2*sea-y+.017*sample(x*16, y*270) : y
    const c=[3,9,29]
    light(c,[0,68,85],bell(y0-.49,.25))
    light(c,[55,37,110],spot(x-.06,y0-.28,.42,.3))
    for (let i=0;i<2;i++) {
        const u=x-y0*.185+i*.19
        const base=.355+.105*cos(u*4.7+1.55*i)+.052*sin(u*8.6+.7)+i*.135
        const dy=base-y0
        const ray=.74+.25*cloud(u*51,i*8,4)+.065*sample(u*420,i*5)
        const edge=step(-.037,.015,dy)
        const strength=ray*edge*(1-.38*i)*(.67+.33*sin(4*u-.3))
        light(c,[4,218,101],strength*(bell(dy,.065)+.24*bell(dy,.19)))
        light(c,[0,103,158],strength*bell(dy-.065,.094))
        light(c,[120,31,162],strength*bell(dy-.159,.083)*.52)
    }
    light(c,[133,97,135],bell(y0-.642,.06))
    for(let i=0;i<3;i++){
        const ridge=.622+i*.025-.062*abs(x-.51)*2+cloud(x*4.6,15*i)*.082
        if(y0>ridge) {
            const b=13-i*5
            c[0]=b; c[1]=b*1.8; c[2]=b*2.2+11
        }
    }
    if (ref) {
        const reflect=.16+.18*step(.68,.92,y)+.095*sample(x*9,y*375)
        for(let i=0;i<3;i++) c[i]*=reflect
        light(c,[6,13,22],.64)
        light(c,ice,.07*bell(y-sea,.002))
    }
    return c
}

function horizon(x,y) {
    const h=.568
    const side=step(.16,.88,x)
    const tint=mix([25,156,255],[255,45,138],side)
    const c=[6,5,21]
    if(y<=h) {
        light(c,[48,31,90],bell(y-.34,.22))
        light(c,tint,bell(y-h,.175)*.85+bell(y-h,.042)*.35)
        const dx=x-.635,dy=(y-.442)*aspect, r=hypot(dx,dy)
        light(c,[255,59,114],.3*bell(r-.159,.085))
        if (r<.159) {
            const t=step(-.159,.159,dy)
            const a=mix([255,202,165],[242,56,143],t)
            for(let i=0;i<3;i++) c[i]=a[i]
        }
        const streak=sample(x*3, y*100)
        light(c,[83,57,122],step(.24,.91,streak)*bell(y-.47,.093)*.29)
        for(let k=0;k<4;k++) {
            const elev=.54+.012*k-(.16-.024*k)*pow(abs(x-.52)*2,1.8)+.059*cloud(x*6,39*k,5)
            if(y>elev) {
                const f=(4-k)*.11
                c[0]=11+tint[0]*f*.46; c[1]=8+tint[1]*f*.69; c[2]=32+192*f
            }
        }
        light(c,white,bell(y-h,.0018)*.66)
    } else {
        const t=y-h, g=sample(x*14/(t+.23),6*sample(x*3,y*290)+y*230)
        const q=sample(x*5,y*330)
        light(c,[19,22,55],bell(t,.33))
        light(c,tint,bell(t,.159)*(.28+.26*q+.17*g))
        const s=(x-.635+.045*q)/(.082+t*.35)
        light(c,[242,89,158],bell(s,1)*bell(t,.195)*(1+q*.5+g))
        light(c,[255,188,153],bell(s,1)*bell(t,.16)*step(.32,.68,g))
        light(c,tint,step(.49,.95,q+g*.67)*bell(t,.28)*.43)
    }
    return c
}

function nebula(x,y) {
    const u=x-.5, v=(y-.48)*aspect
    const t=.69*u+.74*v, b=.74*u-.69*v
    const f=cloud(t*2.21,b*2.9), g=cloud(t*5+f*.42,b*6+f,7)
    const dust=cloud(t*10+g,b*12+g*1.53,7)
    const haze=bell(b+.29*f+.07*sin(8*t),.375)*bell(t,.91)
    const m=clamp(.53+.81*f+.38*g+.28*dust)
    const c=[3,4,19]
    light(c,[24,43,142],haze*(.49+m*.88))
    light(c,[93,37,165],pow(m,2)*haze)
    light(c,[30,165,255],haze*step(-.18,.43,g+f+.28*dust)*bell(b+.29*f,.19))
    light(c,[194,110,210],haze*step(.19,.62,dust+.61*g)*m)
    const streams=bell(f+g*.48+.26*dust,.09)
    light(c,[142,173,244],streams*haze*haze*(.13+.47*step(.1,.76,dust+f)))
    light(c,[184,101,201],.89*spot(x-.89,y-.25,.28,.18)*(.6+g))
    const dx=x-.21,dy=(y-.676)*aspect, r=hypot(dx,dy)
    const rim=bell(r-.114,.006)
    if(r<.114){
        c[0]=5; c[1]=6; c[2]=25
        light(c,[48,55,132],pow(r/.114,3)*clamp((dx-dy)*6))
    }
    light(c,ice,rim*clamp((dx-dy)*6)*.8)
    return c
}

function eclipse(x,y) {
    const dx=x-.49, dy=(y-.423)*aspect, r=hypot(dx,dy)
    const a=atan2(dy,dx)
    const flare=clamp(.47+.57*cos(a+1.08))
    const d=r-.337
    const c=[12,7,22]
    light(c,[100,45,65],spot(x-.56,y-.37,.66,.29))
    if (d>=0) {
        const ray=1+.22*cloud(cos(a)*20,sin(a)*20)
        const t=.085+.95*pow(flare,2)
        light(c,[195,56,26],bell(d,.28)*ray*t)
        light(c,[253,144,46],bell(d,.103)*t)
        light(c,[255,199,92],bell(d,.026)*t*ray)
    } else {
        c[0]=9;c[1]=5;c[2]=15
        light(c,[61,25,42],bell(d,.05)*flare)
    }
    light(c,[255,214,129],bell(d,.004)*(flare+.16))
    light(c,[255,210,121],spot(dx-.161,dy+.296,.053)*1.8)
    light(c,amber,spot(dx-.161,dy+.296,.36,.0028)*.66)
    for (let i=0; i<4;i++) {
        const curve=.69+.057*i+.075*sin(x*3.4+.42*i)+.045*x
        if(y>curve){
            const base=bell(y-curve,.042)*(.34+.37*sin(x*2.8+.42*i))
            c[0]=11+116*base; c[1]=7+55*base;c[2]=19+68*base
            light(c,[253,144,81],bell(y-curve,.0019)*.58*bell(x-.62,.32))
        }
    }
    return c
}

function carbon(x,y) {
    const s=y*aspect+.41*x+.22*sin(4.6*x+2.6*y+.57)+.08*cos(4.5*y-.72)
    const p=s*8.6+.34*sin(s*7)
    const t=p-floor(p)
    const lighting=.58+.42*cos(5.3*x-7.5*y+.6)
    const c=[4,5,8]
    light(c,[58,66,79],pow(t,1.52)*(.24+.78*lighting))
    light(c,[111,126,133],bell(t-.94,.023)*lighting)
    light(c,[76,92,112],bell(t-.87,.067)*lighting*.65)
    light(c,[74,82,91],.47*bell(t-.064,.046)*lighting)
    light(c,[63,72,81],.35*bell(x-.8,.17)*bell(y-.65,.15))
    return c
}

function prism(x,y) {
    const c=[12,23,48]
    light(c,[33,99,169],spot(x-.19,y-.68,.51,.28))
    light(c,[110,61,169],spot(x-.89,y-.41,.46,.31))
    for (let i=0;i<4;i++) {
        const a=[.9,-.35,.49,-1.06][i], u=x-[.22,.68,.44,.74][i], v=(y-[.32,.68,.56,.27][i])*aspect
        const dx=u*cos(a)+v*sin(a), dy=-u*sin(a)+v*cos(a)
        const d=max(abs(dx)-.217, abs(dy)-.54)
        const tint=mix([38,223,255],[206,123,246],.5+.5*sin(6*dy+2.5*i))
        if(d>0){
            light(c,tint,bell(d,.045)*.11)
            continue
        }
        const glass=step(-.23,.23,dx)
        const bevel=bell(d+.008,.008)
        const reflect=bell(dx+dy*.63,.067)*.23
        const shade=.34+.32*glass
        for(let k=0;k<3;k++) c[k]*=shade
        light(c,tint,.046+glass*.26+reflect+.27*bevel)
        light(c,white,bell(d,.0017)*(.3+.59*glass)+.20*bell(dx+.19,.006))
        light(c,tint,bell(dx-.28*dy+.07,.11)*.19)
    }
    return c
}

const dustCurve = x => .55+.088*sin(5.4*x-.3)-.19*x
function gold(x,y) {
    const c=[10,7,9]
    const d=y-dustCurve(x)
    const l=.57+.43*pow(sin(x*5+.59),2)
    light(c,[96,51,10],.94*bell(d,.28)*l)
    light(c,[224,122,22],bell(d,.08)*.33*(.83+.58*cloud(x*4,y*9)))
    for(let i=0;i<4;i++){
        const s=d+.058*sin(3.9*x+i*.69)+.017*i
        light(c,amber,l*(bell(s,.019)*.14+bell(s,.0018)*.26))
    }
    return c
}

function platinum(x,y) {
    const u=x-.58*y
    const a=1.65*y+.53*x+.28*sin(3.8*u-.5)+.1*cos(5.6*y+.5*x)
    const t=a+.088*sin(a*7.9+u*2.7)+.031*sin(a*14.6-u)
    const l=.61+.37*cos(x*3.8-y*4.9)
    const c=[7,13,22]
    for (let i=0;i<5;i++){
        const d=t-.11-i*.49
        const sheen=.96*bell(d+.062,.072)+.31*bell(d-.015,.22)
        const lip=bell(d+.09,.018)*.36
        light(c,[148,174,197],sheen*l)
        light(c,[236,231,221],lip*l)
        light(c,[29,54,78],bell(d-.13,.059))
    }
    return c
}

function stars(ctx,id) {
    const count=id==='gold_dust_dark' ? 5100 : id==='midnight_nebula' ? 700 : 265
    ctx.globalCompositeOperation='lighter'
    for (let i=0;i<count;i++) {
        const x=rand(), y=rand(), scale=rand()**6
        if(id==='gold_dust_dark') {
            const spread=(rand()+rand()+rand()-1.5)*(.038+.19*rand()**2)
            const py=dustCurve(x)+.083*sin(x*3.7+1.93*y+.55)+spread-.043
            ctx.fillStyle=rand()<.52 ? '#ffc25e' : '#f98326'
            ctx.globalAlpha=.13+.87*rand()
            ctx.beginPath()
            ctx.arc(x,py*aspect,.00038+scale*.00155,0,Math.PI*2)
            ctx.fill()
            if(rand()<.022) {
                const b=ctx.createRadialGradient(x,py*aspect,0,x,py*aspect,.01+.03*rand())
                b.addColorStop(0,'#ffb54588')
                b.addColorStop(1,'#ff801000')
                ctx.fillStyle=b
                ctx.fillRect(x-.04,py*aspect-.04,.08,.08)
            }
            continue
        }
        if(id==='northern_glow' && y>.50 || id==='cyber_horizon' && y>.32 ||
            id==='midnight_nebula' && hypot(x-.21,(y-.676)*aspect)<.114 ||
            id==='eclipse_silk' && (hypot(x-.49,(y-.423)*aspect)<.35 || y>.63)) continue
        const sy=y*aspect
        ctx.globalAlpha=.3+.65*rand()
        ctx.fillStyle='#edfbff'
        ctx.beginPath()
        ctx.arc(x,sy,.00054+.00116*scale,0,Math.PI*2)
        ctx.fill()
        if(scale>.88 && rand()<.46) {
            const t=ctx.createRadialGradient(x,sy,0,x,sy,.018)
            t.addColorStop(0,'#c7e4ffbd');t.addColorStop(.24,'#8587ff50');t.addColorStop(1,'#675dff00')
            ctx.fillStyle=t
            ctx.fillRect(x-.019,sy-.019,.038,.038)
            ctx.fillStyle='#f8fdff8f'
            ctx.fillRect(x-.009,sy-.0005,.018,.001)
            ctx.fillRect(x-.0005,sy-.013,.001,.026)
        }
    }
}

const styles = {
    liquid_glass: liquid, aurora_silk: auroraSilk, obsidian_velvet: velvet,
    deep_ruby_mist: rubyMist, northern_glow: northernGlow, cyber_horizon: horizon,
    midnight_nebula: nebula, eclipse_silk: eclipse, carbon_waves: carbon,
    frosted_prism: prism, gold_dust_dark: gold, platinum_silk: platinum
}
for(const [index,[id,render]] of Object.entries(styles).entries()) {
    seed=55192+index
    const width=1080, height=1920
    const canvas=createCanvas(width,height), ctx=canvas.getContext('2d')
    const pixels=ctx.createImageData(width,height)
    for (let y=0;y<height;y++) {
        for(let x=0;x<width;x++) {
            const u=(x+.5)/width, v=(y+.5)/height
            const c=render(u,v)
            const vignette=1-.19*((u-.5)**2+2.3*(v-.5)**2)
            const grain=(rand()+rand()-1)*1.25
            const pos=4*(y*width+x)
            for(let k=0;k<3;k++) pixels.data[pos+k]=c[k]*vignette+grain
            pixels.data[pos+3]=255
        }
    }
    ctx.putImageData(pixels,0,0)
    ctx.scale(width,width)
    if([4,5,6,7,10].includes(index)) stars(ctx,id)
    const buffer=canvas.toBuffer('image/webp',86)
    fs.writeFileSync(out+id+'.webp',buffer)
    console.log(id, buffer.length)
}

