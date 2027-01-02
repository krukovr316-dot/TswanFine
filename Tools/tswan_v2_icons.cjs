// Render the five v2.0 launcher designs from their paths, in a 192 dp design space.
// Run from the repository root with Node.js and @napi-rs/canvas 0.1.80.
// The renderer is offline and independent of the Android build.
const { createCanvas, Path2D } = require('@napi-rs/canvas')
const fs = require('node:fs')
const root = 'TMessagesProj/src/main/res-finegram'
const names = ['obsidian_glass', 'aurora_quartz', 'liquid_gold', 'nebula_sapphire', 'frosted_ruby']
const densities = {mdpi:48, hdpi:72, xhdpi:96, xxhdpi:144, xxxhdpi:192}

let seed = 2027, ctx
const random = () => ((seed = (1664525 * seed + 1013904223) >>> 0) / 4294967296)
function surface(size, bounds) {
    const canvas = createCanvas(size, size)
    ctx = canvas.getContext('2d')
    ctx.scale(size / bounds, size / bounds)
    ctx.translate((bounds - 192) / 2, (bounds - 192) / 2)
    ctx.lineJoin = ctx.lineCap = 'round'
    return canvas
}
function stops(g, colors) {
    colors.forEach((value,i) => {
        if (typeof value === 'string') g.addColorStop(i / (colors.length-1), '#' + value)
        else g.addColorStop(value[0], '#' + value[1])
    })
    return g
}
const linear = (x,y,x2,y2,...colors) => stops(ctx.createLinearGradient(x,y,x2,y2), colors)
const radial = (x,y,r,...colors) => stops(ctx.createRadialGradient(x,y,0,x,y,r), colors)
function fill(path, color) {
    ctx.fillStyle = color
    ctx.fill(new Path2D(path))
}
function line(path, color, width) {
    ctx.lineWidth = width
    ctx.strokeStyle = color
    ctx.stroke(new Path2D(path))
}
function dot(x,y,r,color) {
    ctx.fillStyle = color
    ctx.beginPath()
    ctx.arc(x,y,r,0,Math.PI*2)
    ctx.fill()
}
function glow(x,y,r,color,opacity=1,stretch=1,angle=0) {
    ctx.save()
    ctx.translate(x,y)
    ctx.rotate(angle)
    ctx.scale(1,stretch)
    ctx.globalAlpha *= opacity
    dot(0,0,r,radial(0,0,r,color+'ff',color+'6a',color+'17',color+'00'))
    ctx.restore()
}
function star(x,y,r,color) {
    glow(x,y,r*1.6,color,.65)
    glow(x,y,r*1.25,'ffffff',.9,.05,-.28)
    glow(x,y,r,'ffffff',.95,.072,1.29)
    dot(x,y,r*.115,'#ffffff')
}
function silk(curve, background, highlight, thickness, opacity) {
    ctx.save()
    ctx.globalAlpha *= opacity
    fill(curve + ' L260 310 L-80 310 Z', background)
    for (let i=12;i>0;i--) {
        ctx.globalAlpha = opacity * (.013 + .012*(12-i)/12)
        line(curve, highlight, thickness*i*2)
    }
    ctx.globalAlpha = opacity
    line(curve,highlight,thickness)
    ctx.restore()
}
function dust(color,count) {
    for(let i=0;i<count;i++) {
        const x=random()*288-48, y=random()*288-48, r=.14+random()**6*.84
        if(r>.8) glow(x,y,r*5,color,.3)
        dot(x,y,r,'#'+color+['3a','66','98','da'][i%4])
    }
}
// Smooth, seeded noise for the stellar corona. This is baked into the background once.
function nebula() {
    const field = Float32Array.from({length:256*256},random)
    const at = (x,y) => field[(x & 255) | ((y & 255)<<8)]
    const smooth = t => t*t*(3-2*t)
    const mix = (a,b,t) => a+(b-a)*t
    function noise(x,y) {
        const i=Math.floor(x), j=Math.floor(y), u=smooth(x-i), v=smooth(y-j)
        return mix(mix(at(i,j),at(i+1,j),u),mix(at(i,j+1),at(i+1,j+1),u),v)
    }
    const size = ctx.canvas.width, pixels = ctx.createImageData(size,size)
    for(let j=0;j<size;j++) for(let i=0;i<size;i++) {
        let x=i*288/size-144, y=j*288/size-144
        const d=Math.hypot(x,y), a=Math.atan2(y,x)+.4
        let f=0, amp=.54
        for(let k=0;k<6;k++) {
            f+=amp*noise(x/28+19,y/23-21)
            const t=x
            x=1.72*x+1.12*y
            y=1.72*y-1.12*t
            amp*=.54
        }
        const ring=d-61, bright=.54+.35*Math.cos(a*2+2)+.18*Math.sin(a*5)
        const cloud=Math.exp(-Math.abs(ring)/17)*Math.pow(f,3.8)*5
        const beam=Math.exp(-Math.abs(ring)/2.6)
        const light=bright*(cloud+beam*.48)+.2*f*f
        const p=4*(j*size+i)
        pixels.data[p]=2+light*25+Math.pow(light,3)*27
        pixels.data[p+1]=6+light*89+Math.pow(light,2)*32
        pixels.data[p+2]=20+Math.sqrt(light)*116+light*115
        pixels.data[p+3]=255
    }
    ctx.putImageData(pixels,0,0)
    dot(96,96,60.9,radial(101,94,61,'020415','020619','061038','123371'))
    line('M35 96 A61 61 0 1 1 157 96 A61 61 0 1 1 35 96',linear(44,59,135,150,'3aa2ff00','b8fbff','3b54ff1f','d6fcff','244bfd33'),.85)
    glow(71,40,52,'24b4ff',.58,.33,-.43)
    glow(123,150,39,'6e4fff',.52,.38,-.47)
    dust('a6e2ff',330)
    star(73,39.5,8,'8bd7ff')
    star(153,138,4,'a28aff')
}
function background(k) {
    seed=6587+k*981
    const base=surface(864,288)
    ctx.fillStyle=['#06070a','#070c24','#090704','#03051a','#1a030d'][k]
    ctx.fillRect(-48,-48,288,288)
    if(k===0) {
        glow(66,58,158,'455060',.72,.5,-.46)
        glow(148,130,81,'af1033',.56)
        silk('M-65 150 C24 35 100 48 134 -60',linear(53,50,123,128,'0b1019','242833','090a11','00000000'),linear(0,100,117,6,'22233100','b6c3d6','34374400'),.52,.75)
        silk('M-65 230 C20 87 126 222 260 -10',linear(130,123,159,181,'030408','22232d','08080c','030407'),linear(20,144,177,128,'aeb7ca00','c31235','ffc9bf','e0072e','4c020f'),.9,.96)
        silk('M-55 230 C74 108 164 249 250 64',linear(80,169,100,200,'10121a','040408'),linear(23,160,169,190,'07070a00','616978','10111800'),.55,.65)
    } else if(k===1) {
        glow(61,74,129,'108f9b',.77)
        glow(146,143,127,'743fbd',.76)
        for(let i=0;i<175;i++) {
            const t=i/175
            ctx.globalAlpha=.009+.036*(1-t)**3
            line(`M-50 ${82+95*t} C14 ${127+56*t} ${53+66*t} ${-33+91*t} 121 ${26+82*t} S169 ${17+62*t} 240 ${-42+132*t}`,
                linear(0,72,202,45,'3e36a4','67ffbf','36dbff','a163ff','ffaaee'),2.1)
        }
        ctx.globalAlpha=1
        silk('M-60 92 C52 190 139 60 246 196',linear(77,128,112,202,'091431ab','1c1757','030914'),linear(19,135,185,118,'73f9fd00','3fe5ff','de76ff00'),.58,.7)
        glow(68,160,90,'00e7d4',.34,.23,-.25)
        dust('b3ffff',180)
        star(42,57,4.7,'79fffa')
        star(139,164,5,'cf9eff')
    } else if(k===2) {
        glow(127,69,147,'723a0c',.48,.61,-.65)
        const edge=linear(0,100,186,118,'6b290000','be721c','ffeac0','bd6305','593200','ffdc83','cc761800')
        silk('M-69 145 C53 67 18 2 203 -62',linear(20,51,70,102,'371902','0c0907','0b090400'),edge,1,.75)
        silk('M-55 212 C36 81 89 248 248 11',linear(112,114,144,204,'1d0a04','0c0700','53300e','0a0804'),edge,1.4,.98)
        silk('M-58 233 C58 118 130 238 249 42',linear(120,169,141,197,'130b02','241200','050401'),edge,.75,.9)
        glow(36,152,36,'ff940d',.54,.18,-.21)
        dust('ffcd6a',125)
    } else if(k===3) {
        nebula()
    } else {
        glow(117,76,151,'ba1742',.85)
        glow(47,131,99,'840024',.87)
        for(let i=0;i<28;i++) {
            const a=i/28*2*Math.PI, b=a+.14+random()*.42
            const x=96+Math.cos(a)*181, y=91+Math.sin(a)*181
            const x2=96+Math.cos(b)*181,y2=91+Math.sin(b)*181
            const d=23+random()*84, x3=96+Math.cos(b+.34)*d,y3=92+Math.sin(b+.34)*d
            fill(`M${x} ${y} L${x2} ${y2} L${x3} ${y3}Z`,linear(x3,y3,x,y,['ff99a72a','ff00594f','07001971','ffeafa3a','10000abe'][i%5],'14000c06','12000c84'))
        }
        glow(47,37,96,'ff879b',.24,.42,-.75)
        glow(141,178,132,'100014',.93)
        dust('ffe1e8',162)
        star(53,61,4,'ff97b1')
        star(161,103,3.7,'ffe0ff')
    }
    ctx.fillStyle=radial(96,96,149,'00010b00','01021700','01011218','000006b8')
    ctx.fillRect(-48,-48,288,288)
    return base
}
// Each material has independent reflections on the near wing, central crease,
// tucked-under tail, and far wing. The highlight axes deliberately differ.
const materials = [
    [
        '10131b 566175 f1f6ff 8693a4 353d4d 10131a 090a0d 494d59 cdd8e8 303844 080a10 ffffff',
        '0b0c13 364251 090c15 121726 536277 151820 05060b 535766',
        '740321 d91b3c 3e0216 070710 2e3549',
        '120e19 030308 3b4554 0d111a 8e98a7 202634 080912 22222a 9e0a21',
        'e5f4ff', 'ff2147','ff4566'
    ],[
        'e497ff f5e5ff 94eaff 6d91ff 70ffed b2ffec ffffff',
        '8652d6 481782 3db7de 1380a7 51dacc 8bfff6',
        'bd93ff 723ed8 273899 00859d 68f9d1',
        'ffffff 75fff9 8ce1fe 8271f2 ff9ee2 ffd1ec',
        'e8ffff','7bfff5','da9fff'
    ],[
        'b25703 ffe098 fff9d8 ffd65a b95700 ed8a00 ffd878 fffde1 ffd762 a44c00 ffffd9',
        '7c2800 f49b18 783200 461600 862e00 642000 dc780e fff2b2',
        'ffcc5e bc5002 733400 4b1800 b15200',
        'fffed0 ffbf2c cd6202 611f00 e89011 ffdf73 fff5ce db7804 692500',
        'fff4bd','ffac14','ffbc39'
    ],[
        '123dcf 3c8dff bdfbff 379bff 184aff 0e24a1 087dee 7efaff ddffff',
        '208afa 072080 051354 203faa 112b85 43cbff',
        '38d8ff 0d58cc 0d1467 081139 1e4ada',
        'c6fbff 26afff 1b51fd 0723a2 2439c9 6393ff 91d3ff',
        'e4ffff','28c5ff','4477ff'
    ],[
        'fb1741 ff385a ffe5e9 ff8897 e20821 9f001a ff1338 ff958f fff7f9',
        '9c0026 56001a b3002a 6c061e d91934 ff8e91',
        'ff83a3 d81135 840127 490221 b71033',
        'fff4fb ff7079 eb0c35 a00020 ff2047 fe5479 ffd6e5',
        'fff4f8','ff7588','f00932'
    ]
]
function plane(k) {
    const canvas=surface(1728,288)
    const [near,inner,tail,far,ice,tint,light]=materials[k]
    const path='M30.5 94.2 L159.1 42 Q162.5 40.7 161.7 44.1 L138.7 146.9 Q138.2 150.4 135.2 148.7 L104.3 130 L86.1 149.7 Q84.3 151.7 83.8 148.8 L76.8 114.2 L30.6 97.3 Q27.1 95.6 30.5 94.2 Z'
    glow(102,112,92,light,.32,.6,-.58)
    ctx.shadowColor='#000000ed'
    ctx.shadowBlur=55
    ctx.shadowOffsetY=46
    fill(path,'#02040a')
    ctx.shadowBlur=16
    ctx.shadowOffsetY=15
    fill(path,'#04050a')
    ctx.shadowOffsetY=0
    ctx.shadowColor='#00000000'
    ctx.save()
    ctx.clip(new Path2D(path))
    // Paint back to front with a small overlap so there are no transparent seams.
    fill(path,linear(84,150,129,105,...tail.split(' ')))
    fill('M76 112 L164 39 L84 152Z',linear(78,128,165,44,...inner.split(' ')))
    fill('M90.8 121.7 L163 40 L180 160 L136 150Z',linear(162,42,128,152,...far.split(' ')))
    fill('M22 96 L164 40 L77.4 114.6Z',linear(31,96,161,42,...near.split(' ')))
    // Secondary reflections and refracted gemstone facets.
    const tip='L162 41.5Z'
    if(k===1 || k===4 || k===3) {
        const facets=[
            ['M28 96 L59 85 L76 95','faf5ff88','3e73f200'],
            ['M28 96 L74 103 L77.5 114.4','11033482','18023f00'],
            ['M77 114 L95 88 L79 99','ffffff99','ffffff03'],
            ['M78 114.3 L106 90.5 L97 90','16034590','00002900'],
            ['M68 79.5 L89 82.4 L113 72','ffffffc9','ffffff00'],
            ['M75 95 L103 80 L133 54','16024850','00092a00'],
            ['M105 64.5 L120 66 L136 53','fcffffcd','ffffff16'],
            ['M85 150 L88 119 L114 89','ffffff81','5c9aff00'],
            ['M91 121 L103 128 L113 96','ffffff94','ffffff00'],
            ['M104 130 L119 136 L135 105','33034386','12044200'],
            ['M108 132 L120 101 L130 86','ffffff36','ffffffe0'],
            ['M136 151 L134 122 L141 91','fff5ffb9','ffecff02'],
            ['M121 141 L136 149 L131 118','14012986','20002904'],
            ['M149 99 L128 104 L150 76','ffffffe5','fee9ff00']
        ]
        for(const [p,ca,cb] of facets) {
            const [x,y] = p.slice(1).split(' ').map(Number)
            ctx.globalAlpha=k===1 ? .95 : k===4 ? .71 : .46
            fill(p+' '+tip, linear(x,y,161,42,ca,cb))
        }
        ctx.globalAlpha=1
        if(k===4) {
            for(let i=0;i<3200;i++) {
                const x=28+random()*137,y=42+random()*112
                dot(x,y,.04+random()*.29,'#fff6ff40')
            }
            fill('M27 96 L162 41.3 L117 68 L48 102Z',linear(72,77,80,92,'ffffffa1','ffefff00'))
        }
    } else {
        const reflection=k===2?'ffeaaa':'d4e4ff'
        fill('M26 99 Q101 54 128 57 L161 41 L29 82Z',linear(49,81,124,69,reflection+'20','ffffffa4',reflection+'06'))
        fill('M69 114 Q85 89 139 60 L161 42 L91 109Z',linear(88,93,103,103,reflection+'02','ffffff54','ffffff00'))
        fill('M105 130 Q111 114 125 97 Q151 72 162 44 L161 68 Q155 101 105 130',linear(113,109,159,74,'ffffff00',reflection+'8f','ffffff10'))
        fill('M113 140 Q145 109 155 79 L156 84 Q143 117 133 148Z',linear(138,102,127,144,reflection+'8e',reflection+'00'))
        fill('M83 146 L123 87 L85 152Z',linear(81,139,112,108,ice+'53','ffffff0f'))
        line('M93 122 Q127 76 161 42',linear(90,122,161,42,ice+'00',ice+'61',ice+'00'),1.3)
    }
    // Polished bevels and narrow highlights across the four folds.
    line('M29 96.6 L77.5 114.3 L161.5 42',linear(56,85,134,91,'00000080','000000ca','00000011'),3.5)
    line('M29 96.2 L77.5 113.6 L161.5 41.7',linear(28,92,158,50,ice+'e8',ice+'60','ffffffd4',ice+'0e','ffffffff'),1.35)
    line('M84.6 150 L161.5 42',linear(85,148,161,42,ice+'aa',ice+'0b',tint+'c1','ffffff2a'),.9)
    line('M92.5 122.8 L161.5 42',linear(94,121,161,42,tint+'92','ffffff24',ice+'cd'),1.2)
    line('M92.4 122.3 L139.3 149.9',linear(92,122,139,149,ice+'28',ice+'ea'),1.34)
    line('M77.3 114.5 L84.7 150 L104 129',linear(76,115,101,142,tint+'4a',tint,ice+'87'),1.65)
    const lip = k===0 ? 'ff1642' : ice
    line(path,linear(44,79,148,126,ice,'ffffff',tint+'cb',ice+'e0',lip),1.85)
    line('M136.9 150 L161.7 41',linear(136,150,161,41,ice,'ffffff80',ice+'fa'),2.15)
    line('M26 96 L162 41.5',linear(26,96,161,41,ice+'44',ice,'ffffffaa','ffffff'),2.6)
    if(k===0) {
        line('M76.8 114 L161.5 41.8',linear(78,114,161,42,'ff194b','ff5364','b6001693','ffffff'),1)
        glow(90,103,23,'ff0c31',.54,.12,-.705)
    }
    glow(160,43,33,ice,.88)
    ctx.restore()
    star(160.8,42.7,k===4?8:5.4,ice)
    star(k===2?64:48,k===2?81:87.8,3.8,ice)
    return canvas
}
// Integer area sampling keeps the polished edges intact at launcher size.
function reduce(layer, size) {
    const n=layer.width/size
    const src=layer.getContext('2d').getImageData(0,0,layer.width,layer.height).data
    const out=createCanvas(size,size), c=out.getContext('2d')
    const result=c.createImageData(size,size)
    for(let y=0;y<size;y++) for(let x=0;x<size;x++) {
        let r=0,g=0,b=0,a=0
        for(let j=0;j<n;j++) for(let i=0;i<n;i++) {
            const p=4*((y*n+j)*layer.width+x*n+i), alpha=src[p+3]
            r+=alpha*src[p]
            g+=alpha*src[p+1]
            b+=alpha*src[p+2]
            a+=alpha
        }
        if(a>0) result.data.set([r/a,g/a,b/a,a/(n*n)],4*(y*size+x))
    }
    c.putImageData(result,0,0)
    return out
}
for(const [k,name] of names.entries()) {
    const bg=background(k), fg=plane(k)
    const drawable=root + '/drawable-nodpi/tswan_v2_'
    fs.writeFileSync(drawable+'bg_'+name+'.webp',reduce(bg,432).toBuffer('image/webp',94))
    fs.writeFileSync(drawable+'fg_'+name+'.png',reduce(fg,432).toBuffer('image/png'))
    const legacy=createCanvas(1152,1152), painter=legacy.getContext('2d')
    painter.drawImage(bg,-288,-288,1728,1728)
    painter.drawImage(fg,-288,-288)
    for(const [dpi,size] of Object.entries(densities)) {
        const icon=reduce(legacy,size)
        fs.writeFileSync(root+'/mipmap-'+dpi+'/icon_launcher_tswan_'+name+'.png',icon.toBuffer('image/png'))
    }
}

