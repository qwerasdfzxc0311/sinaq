const CATALOG=[
 {id:'water',name:'Taza suw',price:4000,desc:'Jolǵa alıp júriw ushın.'},
 {id:'bread',name:'Nan',price:6000,desc:'Jol azıǵı.'},
 {id:'first_aid',name:'Dárilik qutı',price:25000,desc:'Qáwipli saparǵa kerek.'},
 {id:'fuel',name:'Janılǵı kanistrı',price:35000,desc:'Mashina saparı ushın.'},
 {id:'map',name:'Aymaq kartası',price:12000,desc:'Baǵdar hám geografiyalıq belgiler.'}
];
export class EconomyEngine{
 constructor(){this.wallet=250000;this.inventory={water:2,bread:1,first_aid:1,fuel:0,map:0};this.transactions=[];this.currentShop=null;this.$=id=>document.getElementById(id);this.$('shop-close')?.addEventListener('click',()=>this.close());addEventListener('keydown',e=>{if(e.code==='Escape'&&this.isOpen())this.close()})}
 isOpen(){return!!this.currentShop}
 updateHud(){const el=this.$('wallet');if(el)el.textContent=this.wallet.toLocaleString('uz-UZ')+' so‘m';const w=this.$('shop-wallet');if(w)w.textContent='Qarjı: '+this.wallet.toLocaleString('uz-UZ')+' so‘m'}
 openShop(npc){this.currentShop=npc;this.$('shop-title').textContent=npc.name||'Jergilikli dúkan';this.$('shop-panel').classList.add('open');this.$('shop-message').textContent='Satıp alǵan zatlarıń saqlanadı.';this.render();this.updateHud()}
 close(){this.currentShop=null;this.$('shop-panel')?.classList.remove('open')}
 render(){const list=this.$('shop-items');list.replaceChildren();for(const item of CATALOG){const row=document.createElement('div'),info=document.createElement('div'),name=document.createElement('strong'),desc=document.createElement('small'),buy=document.createElement('button');row.className='shop-item';name.textContent=item.name+' · '+item.price.toLocaleString('uz-UZ')+' so‘m';desc.textContent=item.desc+' Sanda: '+(this.inventory[item.id]||0);info.append(name,desc);buy.textContent='Satıp alıw';buy.disabled=this.wallet<item.price;buy.addEventListener('click',()=>this.buy(item));row.append(info,buy);list.append(row)}this.updateHud()}
 buy(item){if(this.wallet<item.price){this.$('shop-message').textContent='Qarj jetispeydi.';return false}this.wallet-=item.price;this.inventory[item.id]=(this.inventory[item.id]||0)+1;this.transactions.unshift({type:'buy',item:item.id,price:item.price,at:Date.now()});this.transactions=this.transactions.slice(0,40);this.$('shop-message').textContent=item.name+' satıp alındı.';this.render();return true}
 reward(amount,reason='Tapsırma sıylıǵı'){const value=Math.max(0,Math.floor(amount));this.wallet+=value;this.transactions.unshift({type:'reward',reason,amount:value,at:Date.now()});this.transactions=this.transactions.slice(0,40);this.updateHud();return value}
 serialize(){return{wallet:this.wallet,inventory:{...this.inventory},transactions:this.transactions.slice(0,40)}}
 restore(data){if(!data||typeof data!=='object')return;if(Number.isFinite(data.wallet))this.wallet=Math.max(0,Math.min(100000000,data.wallet));if(data.inventory&&typeof data.inventory==='object')for(const item of CATALOG)if(Number.isInteger(data.inventory[item.id]))this.inventory[item.id]=Math.max(0,Math.min(999,data.inventory[item.id]));if(Array.isArray(data.transactions))this.transactions=data.transactions.slice(0,40);this.updateHud()}
}
