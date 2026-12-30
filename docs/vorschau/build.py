# Baut docs/vorschau/dist/index.html: Nachbau der Oberfläche als eine Datei, mit eingebetteten Schriften und Bildern.
import base64, os
W = os.path.dirname(os.path.abspath(__file__))
src = open(f'{W}/src/werkstatt.html').read().replace('%%APPCSS%%', '')
app = open(f'{W}/src/app.js').read().rstrip(); assert app.endswith('}')
app = app[:-1] + '\n' + open(f'{W}/src/player.js').read() + '\n' + open(f'{W}/src/installer.js').read() + '\nwindow.__D = { POP, CW, UPD, IN, st, menue: inMenu };\n}\n'
b = lambda p: base64.b64encode(open(p, 'rb').read()).decode()
A = f'{W}/assets'
fonts = [('Disp', 500, 'inter_display_medium'), ('Disp', 600, 'inter_display_semibold'), ('Disp', 700, 'inter_display_bold'), ('Txt', 400, 'inter_text_regular'), ('Txt', 500, 'inter_text_medium'), ('Txt', 600, 'inter_text_semibold')]
css = ''.join(f"@font-face{{font-family:{f};font-weight:{w};font-display:block;src:url(data:font/woff2;base64,{b(f'{A}/{n}.woff2')}) format('woff2')}}\n" for f, w, n in fonts)
css += f"@font-face{{font-family:Mdi;src:url(data:font/woff2;base64,{b(f'{A}/mdi.woff2')}) format('woff2')}}\n"
imgs = 'const IMG={' + ','.join(f"{os.path.splitext(n)[0]}:'data:image/jpeg;base64,{b(f'{A}/{n}')}'" for n in sorted(os.listdir(A)) if n.endswith('.jpg')) + '};'
os.makedirs(f'{W}/dist', exist_ok=True)
open(f'{W}/dist/index.html', 'w').write(src.replace('%%FONTS%%', css).replace('%%IMGS%%', imgs).replace('%%APP%%', app))
