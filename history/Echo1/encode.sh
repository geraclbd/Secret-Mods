set -eu
regular=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf
bold=/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf
filter="hqdn3d=3:2:4.5:3,pad=680:624:0:0:0x0C121A,drawbox=x=0:y=544:w=iw:h=1:c=0x354352:t=fill,drawtext=fontfile=$bold:text='THE UNSEEN':fontsize=15:x=24:y=565:fontcolor=0xFF8557,drawtext=fontfile=$regular:text='ДРУГОЙ ТЫ    /    ECHO 01':fontsize=13:x=24:y=589:fontcolor=0xBCCCD8"
label(){
 filter="$filter,drawtext=fontfile=$bold:text='$3':enable='between(n,$1,$2)':fontsize=22:x=w-tw-24:y=574:fontcolor=0xF5F2ED"
}
label 0 27 '01   Копия'
label 28 54 '02   Излом'
label 55 77 '03   Раскрытие'
label 78 99 'Стойка'
label 100 128 'Удар когтями'
label 129 158 'Укус'
label 159 181 'Захват крюками'
label 182 199 'Возврат в стойку'
ffmpeg -v error -y -framerate 20 -start_number 1 -i frames/f%04d.png -vf "$filter" -pix_fmt yuv420p -c:v libx264 -preset medium -crf 16 -movflags +faststart release/OtherYou-Echo.mp4
ffprobe -v error -select_streams v -show_entries stream=codec_name,width,height,nb_frames,duration release/OtherYou-Echo.mp4
